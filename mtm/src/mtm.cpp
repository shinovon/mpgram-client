/*
Copyright (c) 2026 Arman Jussupgaliyev
*/

#include <e32base.h>
#include <mtmdef.hrh>
#include <mtmdef.h>
#include <mtmuids.h>
#include <txtrich.h>
#include <msvstore.h>
#include <msvids.h>
#include <mmsvattachmentmanager.h>

#include "mtm.h"
#include "launcher.h"

EXPORT_C CMpgramMtm* CMpgramMtm::NewL(CRegisteredMtmDll& aRegisteredMtmDll, CMsvSession& aSession)
{
	return new (ELeave) CMpgramMtm(aRegisteredMtmDll, aSession);
}

CMpgramMtm::CMpgramMtm(CRegisteredMtmDll& aRegisteredMtmDll, CMsvSession& aSession) :
	CBaseMtm(aRegisteredMtmDll, aSession)
{
}

CMpgramMtm::~CMpgramMtm()
{
}

void CMpgramMtm::SaveMessageL()
{
	if (!HasContext()) User::Leave(KErrNotReady);

	CMsvStore* store = Entry().EditStoreL();
	CleanupStack::PushL(store);
	StoreBodyL(*store);
	store->CommitL();
	CleanupStack::PopAndDestroy(); // store
}

void CMpgramMtm::LoadMessageL()
{
	if (!HasContext()) User::Leave(KErrNotReady);

	CMsvStore* store = Entry().ReadStoreL();
	CleanupStack::PushL(store);
	if (store->HasBodyTextL()) {
		RestoreBodyL(*store);
	}
	CleanupStack::PopAndDestroy(); // store
}

TMsvPartList CMpgramMtm::ValidateMessage(TMsvPartList aPartList)
{
	return KMsvMessagePartNone;
}

TMsvPartList CMpgramMtm::Find(const TDesC& aTextToFind, TMsvPartList aPartList)
{
	return KMsvMessagePartNone;
}

CMsvOperation* CMpgramMtm::ReplyL(TMsvId aDestination, TMsvPartList aPartList, TRequestStatus& aCompletionStatus)
{
	User::Leave(KErrNotSupported);
	return NULL;
}

CMsvOperation* CMpgramMtm::ForwardL(TMsvId aDestination, TMsvPartList aPartList, TRequestStatus& aCompletionStatus)
{
	User::Leave(KErrNotSupported);
	return NULL;
}

void CMpgramMtm::AddAddresseeL(const TDesC& aRealAddress)
{
	AddAddresseeL(EMsvRecipientTo, aRealAddress);
}

void CMpgramMtm::AddAddresseeL(const TDesC& aRealAddress, const TDesC& aAlias)
{
	AddAddresseeL(EMsvRecipientTo, aRealAddress);
}

void CMpgramMtm::AddAddresseeL(TMsvRecipientType aType, const TDesC& aRealAddress)
{
	if (iAddresseeList == NULL) {
		User::Leave(KErrNotReady);
	}
	iAddresseeList->AppendL(aType, aRealAddress);
}

void CMpgramMtm::AddAddresseeL(TMsvRecipientType aType, const TDesC& aRealAddress, const TDesC& aAlias)
{
	AddAddresseeL(aType, aRealAddress);
}

void CMpgramMtm::RemoveAddressee(TInt aIndex)
{
	if (iAddresseeList != NULL && aIndex >= 0 && aIndex < iAddresseeList->Count()) {
		iAddresseeList->Delete(aIndex);
	}
}

TInt CMpgramMtm::QueryCapability(TUid aCapability, TInt& aResponse)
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

void CMpgramMtm::InvokeSyncFunctionL(TInt aFunctionId, const CMsvEntrySelection& aSelection, TDes8& aParameter)
{
	User::Leave(KErrNotSupported);
}

TMsvId CMpgramMtm::DefaultServiceL() const
{
	return KMsvLocalServiceIndexEntryId;
}

static void GetFileL(CBaseMtm& aMtm, TFileName& aFile) {
	CMsvStore* store = aMtm.Entry().ReadStoreL();
	CleanupStack::PushL(store);

	MMsvAttachmentManager& manager = store->AttachmentManagerL();
	if (manager.AttachmentCount() <= 0) {
		User::Leave(KErrNotFound);
	}

	CMsvAttachment* att = manager.GetAttachmentInfoL(0);
	CleanupStack::PushL(att);

	aFile.Copy(att->FilePath());
	if (aFile.Length() == 0) {
		RFile file = manager.GetAttachmentFileL(0);
		CleanupClosePushL(file);
		User::LeaveIfError(file.FullName(aFile));
		CleanupStack::PopAndDestroy(); // file
	}

	CleanupStack::PopAndDestroy(); // att
	CleanupStack::PopAndDestroy(); // store
}

CMsvOperation* CMpgramMtm::InvokeAsyncFunctionL(TInt aFunctionId, const CMsvEntrySelection& aSelection, TDes8& aParameter, TRequestStatus& aCompletionStatus)
{
	if (aFunctionId != KMTMStandardFunctionsSendMessage) {
		User::Leave(KErrNotSupported);
	}
	if (aSelection.Count() > 1) User::Leave(KErrNotSupported);
	if (aSelection.Count() == 1) SwitchCurrentEntryL(aSelection.At(0));
	if (!HasContext()) User::Leave(KErrNotReady);

	LoadMessageL();
	TFileName file;
	GetFileL(*this, file);
	LaunchL(file);

	return CMsvCompletedOperation::NewL(Session(), Type(), KNullDesC8, Entry().Entry().iServiceId, aCompletionStatus);
}

void CMpgramMtm::ContextEntrySwitched()
{
	if (iAddresseeList != NULL) {
		iAddresseeList->Reset();
	}
}
