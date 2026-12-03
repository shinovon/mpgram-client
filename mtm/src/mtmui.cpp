/*
Copyright (c) 2026 Arman Jussupgaliyev
*/

#include <mtmuidef.hrh>
#include <msvapi.h>
#include <mmsvattachmentmanager.h>
#include <msvids.h>

#include "mtmui.h"
#include "launcher.h"

EXPORT_C CMpgramMtmUi* CMpgramMtmUi::NewL(CBaseMtm& aBaseMtm, CRegisteredMtmDll& aRegisteredMtmDll)
{
	CMpgramMtmUi* self = new (ELeave) CMpgramMtmUi(aBaseMtm, aRegisteredMtmDll);
	CleanupStack::PushL(self);
	self->ConstructL();
	CleanupStack::Pop();
	return self;
}

CMpgramMtmUi::CMpgramMtmUi(CBaseMtm& aBaseMtm, CRegisteredMtmDll& aRegisteredMtmDll) :
	CBaseMtmUi(aBaseMtm, aRegisteredMtmDll)
{
}

CMpgramMtmUi::~CMpgramMtmUi()
{
}

void CMpgramMtmUi::GetResourceFileName(TFileName& aFileName) const
{
	aFileName = _L("c:\\resource\\messaging\\mpgrammtmui.rsc");
}

CMsvOperation* CMpgramMtmUi::CancelL(TRequestStatus& aStatus, const CMsvEntrySelection& aSelection)
{
	User::Leave(KErrNotSupported);
	return NULL;
}

CMsvOperation* CMpgramMtmUi::OpenL(TRequestStatus& aStatus)
{
	User::Leave(KErrNotSupported);
	return NULL;
}

CMsvOperation* CMpgramMtmUi::OpenL(TRequestStatus& aStatus, const CMsvEntrySelection& aSelection)
{
	User::Leave(KErrNotSupported);
	return NULL;
}

CMsvOperation* CMpgramMtmUi::CloseL(TRequestStatus& aStatus)
{
	User::Leave(KErrNotSupported);
	return NULL;
}

CMsvOperation* CMpgramMtmUi::CloseL(TRequestStatus& aStatus, const CMsvEntrySelection& aSelection)
{
	User::Leave(KErrNotSupported);
	return NULL;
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

CMsvOperation* CMpgramMtmUi::EditL(TRequestStatus& aStatus)
{
	if (iBaseMtm.Entry().Entry().iType.iUid == KUidMsvMessageEntryValue) {
		iBaseMtm.LoadMessageL();
		TFileName file;
		GetFileL(iBaseMtm, file);
		LaunchL(file);
		return CMsvCompletedOperation::NewL(Session(), Type(), KNullDesC8, KMsvLocalServiceIndexEntryId, aStatus, KErrNone);
	}
	User::Leave(KErrNotSupported);
	return NULL;
}

CMsvOperation* CMpgramMtmUi::EditL(TRequestStatus& aStatus, const CMsvEntrySelection& aSelection)
{
	iBaseMtm.SwitchCurrentEntryL(aSelection.At(0));
	return EditL(aStatus);
}

CMsvOperation* CMpgramMtmUi::ViewL(TRequestStatus& aStatus)
{
	User::Leave(KErrNotSupported);
	return NULL;
}

CMsvOperation* CMpgramMtmUi::ViewL(TRequestStatus& aStatus, const CMsvEntrySelection& aSelection)
{
	User::Leave(KErrNotSupported);
	return NULL;
}

CMsvOperation* CMpgramMtmUi::ReplyL(TMsvId aDestination, TMsvPartList aPartList, TRequestStatus& aCompletionStatus)
{
	User::Leave(KErrNotSupported);
	return NULL;
}

CMsvOperation* CMpgramMtmUi::ForwardL(TMsvId aDestination, TMsvPartList aPartList, TRequestStatus& aCompletionStatus)
{
	User::Leave(KErrNotSupported);
	return NULL;
}

static void LaunchSelectionL(CBaseMtm& aBaseMtm, const CMsvEntrySelection& aSelection)
{
	if (aSelection.Count() > 1) User::Leave(KErrNotSupported);
	if (aSelection.Count() == 1) aBaseMtm.SwitchCurrentEntryL(aSelection.At(0));
	if (!aBaseMtm.HasContext()) User::Leave(KErrNotReady);

	aBaseMtm.LoadMessageL();
	TFileName file;
	GetFileL(aBaseMtm, file);
	LaunchL(file);
}

void CMpgramMtmUi::InvokeSyncFunctionL(TInt aFunctionId, const CMsvEntrySelection& aSelection, TDes8& aParameter)
{
	if (aFunctionId != KMtmUiFunctionSendAs) User::Leave(KErrNotSupported);
	
	LaunchSelectionL(iBaseMtm, aSelection);
}

CMsvOperation* CMpgramMtmUi::InvokeAsyncFunctionL(TInt aFunctionId, const CMsvEntrySelection& aSelection, TRequestStatus& aCompletionStatus, TDes8& aParameter)
{
	if (aFunctionId != KMtmUiFunctionSendAs) User::Leave(KErrNotSupported);

	LaunchSelectionL(iBaseMtm, aSelection);
	return CMsvCompletedOperation::NewL(Session(), iBaseMtm.Type(), KNullDesC8, iBaseMtm.Entry().Entry().iServiceId, aCompletionStatus);
}
