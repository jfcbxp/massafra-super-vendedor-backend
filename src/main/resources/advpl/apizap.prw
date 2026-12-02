#Include 'protheus.ch'
#Include 'FWMVCDEF.ch'
#Include "RestFul.CH"
#include "tbiconn.ch"
#INCLUDE 'totvs.ch'
#INCLUDE "restful.ch"
WSRESTFUL APIZAP DESCRIPTION "servico REST APIZAP" FORMAT APPLICATION_JSON

WSMETHOD PUT UPDAGE DESCRIPTION "Atualiza a observacao e status de um agendamento" PATH "/v1/atualizar" TTALK "v1"
WSMETHOD POST CADAGE DESCRIPTION "Cadastra um agendamento" PATH "/v1/cadastrar" TTALK "v1"
WSMETHOD DELETE DELAGE DESCRIPTION "Deleta um agendamento" PATH "/v1/deletar" TTALK "v1"
WSMETHOD POST CRIORC DESCRIPTION "Cria um orcamento para o aplicativo" PATH "/v1/orcamento" TTALK "v1"


END WSRESTFUL

WSMETHOD POST CADAGE WSSERVICE APIZAP
	aArea		:= GetArea()
	cBody := ::GetContent()
	oJson := JsonObject():New()
	ret := oJson:FromJson(cBody)
	::SetContentType("application/json")

        Reclock("ZAP",.T.)
		ZAP->ZAP_FILIAL    :=  PadR(FWNoAccent(ALLTRIM(oJson['empresa'])),TamSX3("ZAP_FILIAL")[1])
		ZAP->ZAP_CODIGO    :=  "000001"
		ZAP->ZAP_VEND      :=  PadR(FWNoAccent(ALLTRIM(oJson['codigoVendedor'])),TamSX3("ZAP_VEND")[1])
		ZAP->ZAP_DATA      :=  CTOD(oJson['dataAgendamento'])
		ZAP->ZAP_HORAI     :=  PadR(FWNoAccent(ALLTRIM(oJson['horaInicial'])),TamSX3("ZAP_HORAI")[1])
		ZAP->ZAP_HORAF     :=  PadR(FWNoAccent(ALLTRIM(oJson['horaFinal'])),TamSX3("ZAP_HORAF")[1])
		ZAP->ZAP_CLIENT    :=  PadR(FWNoAccent(ALLTRIM(oJson['codigoCliente'])),TamSX3("ZAP_CLIENT")[1])
		ZAP->ZAP_LOJA      :=  PadR(FWNoAccent(ALLTRIM(oJson['lojaCliente'])),TamSX3("ZAP_LOJA")[1])
		ZAP->ZAP_NOME      :=  PadR(FWNoAccent(ALLTRIM(oJson['nomeCliente'])),TamSX3("ZAP_NOME")[1])
		ZAP->ZAP_SITUA     :=  "1"
		ZAP->ZAP_VALOR     :=  oJson['valor']
		ZAP->ZAP_OBS       := PadR(FWNoAccent(ALLTRIM(oJson['observacao'])),TamSX3("ZAP_OBS")[1])
		ZAP->(MsUnLock())
		oJson['id'] := ZAP->(Recno())
		::SetResponse(oJson:toJSON())
	FreeObj(oJson)

	RestArea(aArea)
Return(.T.)

WSMETHOD PUT UPDAGE WSSERVICE APIZAP
	aArea		:= GetArea()
	cBody := ::GetContent()
	oJson := JsonObject():New()
	ret := oJson:FromJson(cBody)
	::SetContentType("application/json")
	IF oJson['id'] > 0
		_cObs := PadR(FWNoAccent(ALLTRIM(oJson['observacao'])),TamSX3("ZAP_OBS")[1])
		_cSitua := ALLTRIM(oJson['situacao'])
		Do Case
			Case _cSitua == "Remarcado"
				_cSitua :=  "2"
			Case _cSitua == "Cliente nao compareceu"
				_cSitua :=  "3"
			Case _cSitua == "Concluido"
				_cSitua :=  "4"
			OtherWise
				_cSitua := "1"
		EndCase
		_cSql := " UPDATE "+RETSQLNAME("ZAP")+" SET ZAP_OBS = '"+_cObs+"',ZAP_SITUA = '"+_cSitua+"' WHERE R_E_C_N_O_ = "+cValToChar(oJson['id'])
		TCSQLEXEC(_cSql)

		IF _cSitua == "2" .AND. !EMPTY(ALLTRIM(oJson['dataAgendamento'])) .AND. !EMPTY(ALLTRIM(oJson['horaInicial']))

			ZAP->(dbGoTo(oJson['id']))

			_cFi   := ZAP->ZAP_FILIAL
			_cCod  := ZAP->ZAP_CODIGO
			_cVend := ZAP->ZAP_VEND
			_cCli  := ZAP->ZAP_CLIENT
			_cLoj  := ZAP->ZAP_LOJA
			_cNome := ZAP->ZAP_NOME
			_nValo := ZAP->ZAP_VALOR

			Reclock("ZAP",.T.)
				ZAP->ZAP_FILIAL    :=  _cFi
				ZAP->ZAP_CODIGO    :=  _cCod
				ZAP->ZAP_VEND      :=  _cVend
				ZAP->ZAP_DATA      :=  CTOD(oJson['dataAgendamento'])
				ZAP->ZAP_HORAI     :=  PadR(FWNoAccent(ALLTRIM(oJson['horaInicial'])),TamSX3("ZAP_HORAI")[1])
				ZAP->ZAP_HORAF     :=  PadR(FWNoAccent(ALLTRIM(oJson['horaFinal'])),TamSX3("ZAP_HORAF")[1])
				ZAP->ZAP_CLIENT    :=  _cCli
				ZAP->ZAP_LOJA      :=  _cLoj
				ZAP->ZAP_NOME      :=  _cNome
				ZAP->ZAP_SITUA     :=  "1"
				ZAP->ZAP_VALOR     :=  _nValo
				ZAP->ZAP_OBS       := _cObs
			ZAP->(MsUnLock())


		ENDIF

		::SetResponse(oJson:toJSON())

	ENDIF
	FreeObj(oJson)

	RestArea(aArea)
Return(.T.)


WSMETHOD DELETE DELAGE WSSERVICE APIZAP
	aArea		:= GetArea()
	cBody := ::GetContent()
	oJson := JsonObject():New()
	ret := oJson:FromJson(cBody)
	::SetContentType("application/json")
	IF oJson['id'] > 0
		_cSql := " UPDATE "+RETSQLNAME("ZAP")+" SET D_E_L_E_T_ = '*', R_E_C_D_E_L_ = R_E_C_N_O_ WHERE R_E_C_N_O_ = "+cValToChar(oJson['id'])
		TCSQLEXEC(_cSql)
		::SetResponse(oJson:toJSON())
	ENDIF
	FreeObj(oJson)

	RestArea(aArea)
Return(.T.)

WSMETHOD POST CRIORC WSSERVICE APIZAP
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
	Local nItem := 0
	Local nQuantidade := 0
	Local nPreco := 0
	Local nTotal := 0
	Local lSucesso := .F.
	Private lMsHelpAuto := .T.
	Private lMsErroAuto := .F.
	Private INCLUI := .T.
	Private ALTERA := .F.

	::SetContentType("application/json")
	xResultadoJson := oJson:FromJson(cBody)
	If (ValType(xResultadoJson) == "C" .AND. !Empty(AllTrim(xResultadoJson))) .OR. ;
			(ValType(xResultadoJson) == "L" .AND. !xResultadoJson)
		oResposta["sucesso"] := .F.
		oResposta["mensagem"] := "JSON invalido."
		::SetStatus(400)
		::SetResponse(oResposta:ToJson())
		FreeObj(oJson)
		FreeObj(oResposta)
		RestArea(aArea)
		Return(.T.)
	EndIf

	If ValType(oJson["empresa"]) == "C"
		cFilial := AllTrim(oJson["empresa"])
	EndIf
	If ValType(oJson["codigoCliente"]) == "C"
		cCodigoCliente := AllTrim(oJson["codigoCliente"])
	EndIf
	If ValType(oJson["lojaCliente"]) == "C"
		cLojaCliente := AllTrim(oJson["lojaCliente"])
	EndIf
	If ValType(oJson["codigoVendedor"]) == "C"
		cCodigoVendedor := AllTrim(oJson["codigoVendedor"])
	EndIf
	If ValType(oJson["itens"]) == "A"
		aReqItens := oJson["itens"]
	EndIf

	If Empty(cCodigoCliente) .AND. Empty(cLojaCliente)
		cCodigoCliente := AllTrim(SuperGetMV("MV_CLIPAD",, "000001"))
		cLojaCliente := AllTrim(SuperGetMV("MV_LOJAPAD",, "01"))
	EndIf

	If Empty(cFilial) .OR. Empty(cCodigoCliente) .OR. Empty(cLojaCliente) .OR. Empty(cCodigoVendedor)
		cErro := "Filial, cliente padrao e vendedor sao obrigatorios."
	ElseIf Len(aReqItens) == 0 .OR. Len(aReqItens) > 50
		cErro := "Informe entre 1 e 50 produtos."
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
			If ValType(aReqItens[nItem]) != "O" .OR. ;
					ValType(aReqItens[nItem]["codigoProduto"]) != "C" .OR. ;
					ValType(aReqItens[nItem]["quantidade"]) != "N"
				cErro := "Item de orcamento invalido."
				Exit
			EndIf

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
	EndIf

	::SetResponse(oResposta:ToJson())
	FreeObj(oJson)
	FreeObj(oResposta)
	RestArea(aArea)
Return(.T.)
