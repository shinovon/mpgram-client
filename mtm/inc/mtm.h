/*
Copyright (c) 2026 Arman Jussupgaliyev
*/

#include <mtclbase.h>

class CMpgramMtm : public CBaseMtm
{
public:
	IMPORT_C static CMpgramMtm* NewL(CRegisteredMtmDll& aRegisteredMtmDll, CMsvSession& aSession);
	~CMpgramMtm();

	void SaveMessageL();
	void LoadMessageL();
	TMsvPartList ValidateMessage(TMsvPartList aPartList);
	TMsvPartList Find(const TDesC& aTextToFind, TMsvPartList aPartList);
	CMsvOperation* ReplyL(TMsvId aDestination, TMsvPartList aPartList, TRequestStatus& aCompletionStatus);
	CMsvOperation* ForwardL(TMsvId aDestination, TMsvPartList aPartList, TRequestStatus& aCompletionStatus);
	void AddAddresseeL(const TDesC& aRealAddress);
	void AddAddresseeL(const TDesC& aRealAddress, const TDesC& aAlias);
	void AddAddresseeL(TMsvRecipientType aType, const TDesC& aRealAddress);
	void AddAddresseeL(TMsvRecipientType aType, const TDesC& aRealAddress, const TDesC& aAlias);
	void RemoveAddressee(TInt aIndex);
	TInt QueryCapability(TUid aCapability, TInt& aResponse);
	TMsvId DefaultServiceL() const;
	void InvokeSyncFunctionL(TInt aFunctionId, const CMsvEntrySelection& aSelection, TDes8& aParameter);
	CMsvOperation* InvokeAsyncFunctionL(TInt aFunctionId, const CMsvEntrySelection& aSelection, TDes8& aParameter, TRequestStatus& aCompletionStatus);

	TInt Extension_(TUint aExtensionId, TAny*& a0, TAny* a1) { return 0; }

protected:
	void ContextEntrySwitched();

private:
	CMpgramMtm(CRegisteredMtmDll& aRegisteredMtmDll, CMsvSession& aSession);
};
