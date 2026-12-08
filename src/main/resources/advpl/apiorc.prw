#Include 'protheus.ch'
#Include 'FWMVCDEF.ch'
#Include "RestFul.CH"
#include "tbiconn.ch"
#INCLUDE 'totvs.ch'
#INCLUDE "restful.ch"
WSRESTFUL APIORC DESCRIPTION "servico REST APIORC" FORMAT APPLICATION_JSON

WSMETHOD POST CRIORC DESCRIPTION "Cria um orcamento para o aplicativo" PATH "/v1/orcamento" TTALK "v1"


END WSRESTFUL

WSMETHOD POST CRIORC WSSERVICE APIORC
	Local aArea := GetArea()
	Local aCab := {}
	Local aItens := {}
	Local aParcelas := {}
	Local aCodigos := {}
	Local aReqItens := {}
	Local cBody := ::GetContent()
	Local cErro := ""
	Local cFilial := ""
	Local cCodigoCliente := ""
	Local cLojaCliente := ""
	Local cCodigoVendedor := ""
	Local cCodigoProduto := ""
	Local oJson := JsonObject():New()
	Local oResposta := JsonObject():New()
	Local xResultadoJson := NIL
	Local xEmpresaGetter := NIL
	Local lFilialVazia := .F.
	Local lClienteVazio := .F.
	Local lLojaVazia := .F.
	Local lVendedorVazio := .F.
	Local nItem := 0
	Local nQuantidade := 0
	Local nQtd := 0
	Local nPreco := 0
	Local nTotal := 0
	Local lSucesso := .F.
	Private lMsHelpAuto := .T.
	Private lMsErroAuto := .F.
	Private INCLUI := .T.
	Private ALTERA := .F.

	::SetContentType("application/json")
	ConOut("[APIORC] POST recebido; tamanho do body=" + cValToChar(Len(cBody)))
	xResultadoJson := oJson:FromJson(cBody)
	ConOut("[APIORC] FromJson concluido; retorno NIL=" + IIF(xResultadoJson == NIL, "S", "N"))
	If xResultadoJson != NIL
		ConOut("[APIORC] FromJson indicou JSON invalido.")
		oResposta["sucesso"] := .F.
		oResposta["mensagem"] := "JSON invalido."
		::SetStatus(400)
		::SetResponse(oResposta:ToJson())
		FreeObj(oJson)
		FreeObj(oResposta)
		RestArea(aArea)
		Return(.T.)
	EndIf

	xEmpresaGetter := oJson:GetJSonObject("empresa")
	ConOut("[APIORC] empresa lookup: bracket=" + cValToChar(oJson["empresa"]) + ;
			" getter=" + cValToChar(xEmpresaGetter) + ;
			" bodyKeyPos=" + cValToChar(At('"empresa"', cBody)))
	cFilial := AllTrim(xEmpresaGetter)
	cCodigoCliente := AllTrim(oJson["codigoCliente"])
	cLojaCliente := AllTrim(oJson["lojaCliente"])
	cCodigoVendedor := AllTrim(oJson["codigoVendedor"])
	aReqItens := oJson["itens"]
	ConOut("[APIORC] Campos extraidos: empresa=" + cValToChar(cFilial) + ;
			" clientePreenchido=" + IIF(Empty(cCodigoCliente), "N", "S") + ;
			" lojaPreenchida=" + IIF(Empty(cLojaCliente), "N", "S") + ;
			" vendedorPreenchido=" + IIF(Empty(cCodigoVendedor), "N", "S") + ;
			" itens=" + cValToChar(Len(aReqItens)))

	If Empty(cCodigoCliente) .AND. Empty(cLojaCliente)
		cCodigoCliente := AllTrim(SuperGetMV("MV_CLIPAD",, "000001"))
		cLojaCliente := AllTrim(SuperGetMV("MV_LOJAPAD",, "01"))
	EndIf

	lFilialVazia := Empty(cFilial)
	lClienteVazio := Empty(cCodigoCliente)
	lLojaVazia := Empty(cLojaCliente)
	lVendedorVazio := Empty(cCodigoVendedor)
	ConOut("[APIORC] Validacao campos: filialVazia=" + IIF(lFilialVazia, "S", "N") + ;
			" clienteVazio=" + IIF(lClienteVazio, "S", "N") + ;
			" lojaVazia=" + IIF(lLojaVazia, "S", "N") + ;
			" vendedorVazio=" + IIF(lVendedorVazio, "S", "N"))

	If lFilialVazia .OR. lClienteVazio .OR. lLojaVazia .OR. lVendedorVazio
		cErro := "Filial, cliente padrao e vendedor sao obrigatorios."
		ConOut("[APIORC] Validacao ramo=campos_obrigatorios")
	ElseIf cFilial != "01" .AND. cFilial != "08"
		cErro := "Filial invalida."
		ConOut("[APIORC] Validacao ramo=filial_invalida")
	ElseIf Len(aReqItens) == 0 .OR. Len(aReqItens) > 50
		cErro := "Informe entre 1 e 50 produtos."
		ConOut("[APIORC] Validacao ramo=quantidade_itens")
	EndIf

	If Empty(cErro)
		cFilAnt := cFilial
	EndIf

	If Empty(cErro)
		DbSelectArea("SA1")
		SA1->(DbSetOrder(1))
		If !SA1->(DbSeek(PadR(cFilial, TamSX3("A1_FILIAL")[1]) + ;
				PadR(cCodigoCliente, TamSX3("A1_COD")[1]) + ;
				PadR(cLojaCliente, TamSX3("A1_LOJA")[1])))
			cErro := "Cliente nao encontrado na filial informada."
		ElseIf SA1->A1_MSBLQL == "1"
			cErro := "Cliente bloqueado para venda."
		EndIf
	EndIf

	If Empty(cErro)
		DbSelectArea("SA3")
		SA3->(DbSetOrder(1))
		If !SA3->(DbSeek(PadR(cFilial, TamSX3("A3_FILIAL")[1]) + ;
				PadR(cCodigoVendedor, TamSX3("A3_COD")[1])))
			cErro := "Vendedor nao encontrado na filial informada."
		EndIf
	EndIf

	If Empty(cErro)
		For nItem := 1 To Len(aReqItens)
			cCodigoProduto := AllTrim(aReqItens[nItem]["codigoProduto"])
			nQuantidade := aReqItens[nItem]["quantidade"]
			If Empty(cCodigoProduto) .OR. nQuantidade <= 0
				cErro := "Codigo e quantidade do produto sao obrigatorios."
				Exit
			EndIf
			If AScan(aCodigos, {|x| x == cCodigoProduto}) > 0
				cErro := "O orcamento nao pode conter produtos duplicados."
				Exit
			EndIf

			DbSelectArea("SB1")
			SB1->(DbSetOrder(1))
			If !SB1->(DbSeek(xFilial("SB1") + PadR(cCodigoProduto, TamSX3("B1_COD")[1])))
				cErro := "Produto nao encontrado: " + cCodigoProduto
				Exit
			EndIf
			If SB1->B1_LOTVEN > 0
				If nQuantidade < SB1->B1_LOTVEN
					nQuantidade := SB1->B1_LOTVEN
				EndIf
				nQtd := Mod(nQuantidade, SB1->B1_LOTVEN)
				If nQtd <> 0
					nQuantidade := Int(nQuantidade / SB1->B1_LOTVEN) * SB1->B1_LOTVEN
					nQuantidade += SB1->B1_LOTVEN
				EndIf
			EndIf

			DbSelectArea("SB0")
			SB0->(DbSetOrder(1))
			If !SB0->(DbSeek(xFilial("SB0") + PadR(cCodigoProduto, TamSX3("B0_COD")[1])))
				cErro := "Preco da tabela 1 nao encontrado para o produto: " + cCodigoProduto
				Exit
			EndIf

			nPreco := SB0->B0_PRV1
			If nPreco <= 0
				cErro := "Produto sem preco valido na tabela 1: " + cCodigoProduto
				Exit
			EndIf

			AAdd(aCodigos, cCodigoProduto)
			AAdd(aItens, {})
			AAdd(aItens[Len(aItens)], {"LR_PRODUTO", SB1->B1_COD, NIL})
			AAdd(aItens[Len(aItens)], {"LR_DESCRI", PadR(SB1->B1_DESC, TamSX3("LR_DESCRI")[1]), NIL})
			AAdd(aItens[Len(aItens)], {"LR_UM", SB1->B1_UM, NIL})
			AAdd(aItens[Len(aItens)], {"LR_DESC", 0, NIL})
			AAdd(aItens[Len(aItens)], {"LR_VALDESC", 0, NIL})
			AAdd(aItens[Len(aItens)], {"LR_TABELA", "1", NIL})
			AAdd(aItens[Len(aItens)], {"LR_LOCAL", SB1->B1_LOCPAD, NIL})
			AAdd(aItens[Len(aItens)], {"LR_VRUNIT", nPreco, NIL})
			AAdd(aItens[Len(aItens)], {"LR_VLRITEM", nPreco * nQuantidade, NIL})
			AAdd(aItens[Len(aItens)], {"LR_VATACAD", nPreco, NIL})
			AAdd(aItens[Len(aItens)], {"LR_DESCPRO", 0, NIL})
			AAdd(aItens[Len(aItens)], {"LR_VEND", PadR(cCodigoVendedor, TamSX3("A3_COD")[1]), NIL})
			AAdd(aItens[Len(aItens)], {"LR_QUANT", nQuantidade, NIL})
			nTotal += nPreco * nQuantidade
		Next
	EndIf

	If Empty(cErro)
		AAdd(aParcelas, {})
		AAdd(aParcelas[Len(aParcelas)], {"L4_DATA", dDatabase, NIL})
		AAdd(aParcelas[Len(aParcelas)], {"L4_VALOR", nTotal, NIL})
		AAdd(aParcelas[Len(aParcelas)], {"L4_FORMA", "CS", NIL})
		AAdd(aParcelas[Len(aParcelas)], {"L4_ADMINIS", " ", NIL})
		AAdd(aParcelas[Len(aParcelas)], {"L4_NUMCART", " ", NIL})
		AAdd(aParcelas[Len(aParcelas)], {"L4_FORMAID", " ", NIL})

		AAdd(aCab, {"LQ_FILIAL", PadR(cFilial, TamSX3("LQ_FILIAL")[1]), NIL})
		AAdd(aCab, {"LQ_VEND", PadR(cCodigoVendedor, TamSX3("A3_COD")[1]), NIL})
		AAdd(aCab, {"LQ_CLIENTE", SA1->A1_COD, NIL})
		AAdd(aCab, {"LQ_LOJA", SA1->A1_LOJA, NIL})
		AAdd(aCab, {"LQ_TIPOCLI", SA1->A1_TIPO, NIL})
		AAdd(aCab, {"LQ_DESCONT", 0, NIL})
		AAdd(aCab, {"LQ_EMISSAO", dDatabase, NIL})
		AAdd(aCab, {"LQ_VLRTOT", nTotal, NIL})
		AAdd(aCab, {"LQ_VLRLIQ", nTotal, NIL})
		AAdd(aCab, {"LQ_OUTROS", 0, NIL})
		AAdd(aCab, {"LQ_TBPRECO", "1", NIL})
		AAdd(aCab, {"LQ_TIPOORC", "E", NIL})

		lMsHelpAuto := .T.
		lMsErroAuto := .F.
		SetFunName("LOJA701BRIN")
		MSExecAuto({|a,b,c,d,e,f,g,h| Loja701(a,b,c,d,e,f,g,h)}, .F., 3, "", "", {}, aCab, aItens, aParcelas)

		If lMsErroAuto
			ConOut("Falha ao criar orcamento do vendedor " + cCodigoVendedor + ": " + MostraErro())
			DisarmTransaction()
			cErro := "O Protheus rejeitou o orcamento. Revise os dados e tente novamente."
		Else
			lSucesso := .T.
		EndIf
	EndIf

	If lSucesso
		oResposta["sucesso"] := .T.
		oResposta["mensagem"] := "Orcamento criado com sucesso."
		oResposta["numero"] := AllTrim(SL1->L1_NUM)
		oResposta["total"] := nTotal
		::SetStatus(200)
	Else
		oResposta["sucesso"] := .F.
		oResposta["mensagem"] := cErro
		::SetStatus(422)
		ConOut("[APIORC] Requisicao rejeitada: " + cErro)
	EndIf
	cFilAnt := "01"
	::SetResponse(oResposta:ToJson())
	FreeObj(oJson)
	FreeObj(oResposta)
	RestArea(aArea)

Return(.T.)
