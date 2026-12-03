/*
Copyright (c) 2026 Arman Jussupgaliyev
*/

#include "mtmuidata.h"

#include <coemain.h>
#include <msvstd.hrh>
#include <mtclbase.h> 
#include <mtmdef.hrh>
#include <msvids.h>
#include <msvuids.h>
#include <mtmuidef.hrh>
#include <mtmuids.h>
#include <eikcore.rsg>
#include <mpgrammtmuidata.rsg>

EXPORT_C CMpgramMtmUiData* CMpgramMtmUiData::NewL(CRegisteredMtmDll& aRegisteredDll)
{
	CMpgramMtmUiData* base = new (ELeave) CMpgramMtmUiData(aRegisteredDll);
	CleanupStack::PushL(base);
	base->ConstructL();
	CleanupStack::Pop();
	return base;
}

CMpgramMtmUiData::~CMpgramMtmUiData()
{
}

void CMpgramMtmUiData::PopulateArraysL()
{
	ReadFunctionsFromResourceFileL(R_MPGRAMMTM_FUNCTION_ARRAY);

	CBitmapArray* icons = new (ELeave) CArrayPtrFlat<CFbsBitmap>(2);
	CleanupStack::PushL(icons);

	CFbsBitmap* bmp = new (ELeave) CFbsBitmap();
	CleanupStack::PushL(bmp);
	User::LeaveIfError(bmp->Create(TSize(16, 16), EColor16MU));
	icons->AppendL(bmp);
	CleanupStack::Pop(bmp);

	iIconArrays->AppendL(icons);
	CleanupStack::Pop(icons);
}

CMpgramMtmUiData::CMpgramMtmUiData(CRegisteredMtmDll& aRegisteredDll) :
	CBaseMtmUiData(aRegisteredDll)
{
}

void CMpgramMtmUiData::GetResourceFileName(TFileName& aFileName) const
{
	aFileName = _L("c:\\resource\\messaging\\mpgrammtmuidata.rsc");
}

TInt CMpgramMtmUiData::OperationSupportedL(TInt aOperationId, const TMsvEntry& aContext) const
{
	if (aOperationId == KMtmUiFunctionSendAs) {
		return KErrNone;
	}
	return R_EIK_TBUF_NOT_AVAILABLE;
}

TInt CMpgramMtmUiData::QueryCapability(TUid aCapability, TInt& aResponse) const
{
	switch (aCapability.iUid) {
	case KUidMtmQueryMaxBodySizeValue:
	case KUidMtmQueryMaxTotalMsgSizeValue:
		aResponse = KMaxTInt;
		break;
	case KUidMtmQuerySendAsMessageSendSupportValue:
	case KUidMtmQuerySupportAttachmentsValue:
	case KUidMtmQueryCanSendMsgValue:
	case 0x100059D4 /*KUidMsvMtmQuerySupportLinks*/:
		aResponse = ETrue;
		break;
	case KUidMtmQueryMaxRecipientCountValue:
		aResponse = 1;
		break;
	case KUidMsvMtmQueryEditorUidValue:
		aResponse = 0;
		break;
	default:
		return KErrNotSupported;
	};
	return KErrNone;
}

const CBaseMtmUiData::CBitmapArray& CMpgramMtmUiData::ContextIcon(const TMsvEntry& aContext, TInt aStateFlags) const
{
	return *iIconArrays->At(0);
}

TBool CMpgramMtmUiData::CanOpenEntryL(const TMsvEntry& aContext, TInt& aReasonResourceId) const
{
	aReasonResourceId = R_EIK_TBUF_NOT_AVAILABLE;
	return EFalse;
}

TBool CMpgramMtmUiData::CanCloseEntryL(const TMsvEntry& aContext, TInt& aReasonResourceId) const
{
	aReasonResourceId = R_EIK_TBUF_NOT_AVAILABLE;
	return EFalse;
}

TBool CMpgramMtmUiData::CanViewEntryL(const TMsvEntry& aContext, TInt& aReasonResourceId) const
{
	aReasonResourceId = R_EIK_TBUF_NOT_AVAILABLE;
	return EFalse;
}

TBool CMpgramMtmUiData::CanEditEntryL(const TMsvEntry& aContext, TInt& aReasonResourceId) const
{
	aReasonResourceId = R_EIK_TBUF_NOT_AVAILABLE;
	return EFalse;
}

TBool CMpgramMtmUiData::CanDeleteFromEntryL(const TMsvEntry& aContext, TInt& aReasonResourceId) const
{
	aReasonResourceId = R_EIK_TBUF_NOT_AVAILABLE;
	return EFalse;
}

TBool CMpgramMtmUiData::CanCopyMoveToEntryL(const TMsvEntry& aContext, TInt& aReasonResourceId) const
{
	aReasonResourceId = R_EIK_TBUF_NOT_AVAILABLE;
	return EFalse;
}

TBool CMpgramMtmUiData::CanCopyMoveFromEntryL(const TMsvEntry& aContext, TInt& aReasonResourceId) const
{
	aReasonResourceId = R_EIK_TBUF_NOT_AVAILABLE;
	return EFalse;
}

TBool CMpgramMtmUiData::CanReplyToEntryL(const TMsvEntry& aContext, TInt& aReasonResourceId) const
{
	aReasonResourceId = R_EIK_TBUF_NOT_AVAILABLE;
	return EFalse;
}

TBool CMpgramMtmUiData::CanForwardEntryL(const TMsvEntry& aContext, TInt& aReasonResourceId) const
{
	aReasonResourceId = R_EIK_TBUF_NOT_AVAILABLE;
	return EFalse;
}

TBool CMpgramMtmUiData::CanCreateEntryL(const TMsvEntry& aParent, TMsvEntry& aNewEntry,
	TInt& aReasonResourceId) const
{
	aReasonResourceId = R_EIK_TBUF_NOT_AVAILABLE;
	return EFalse;
}

TBool CMpgramMtmUiData::CanDeleteServiceL(const TMsvEntry& aService, TInt& aReasonResourceId) const
{
	aReasonResourceId = R_EIK_TBUF_NOT_AVAILABLE;
	return EFalse;
}

TBool CMpgramMtmUiData::CanCancelL(const TMsvEntry& aContext, TInt& aReasonResourceId) const
{
	return EFalse;
}

HBufC* CMpgramMtmUiData::StatusTextL(const TMsvEntry& aContext) const
{
	return HBufC::NewL(0);
}
