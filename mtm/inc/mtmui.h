/*
Copyright (c) 2026 Arman Jussupgaliyev
*/

#include <e32base.h>
#include <mtmuibas.h>

class CMpgramMtmUi : public CBaseMtmUi
{
public:
	IMPORT_C static CMpgramMtmUi* NewL(CBaseMtm& aBaseMtm, CRegisteredMtmDll& aRegisteredMtmDll);
	~CMpgramMtmUi();

	void GetResourceFileName(TFileName& aFileName) const;

	CMsvOperation* CancelL(TRequestStatus& aStatus, const CMsvEntrySelection& aSelection);
	
	CMsvOperation* OpenL(TRequestStatus& aStatus);
	CMsvOperation* OpenL(TRequestStatus& aStatus, const CMsvEntrySelection& aSelection);
	
	CMsvOperation* CloseL(TRequestStatus& aStatus);
	CMsvOperation* CloseL(TRequestStatus& aStatus, const CMsvEntrySelection& aSelection);
	
	CMsvOperation* EditL(TRequestStatus& aStatus);
	CMsvOperation* EditL(TRequestStatus& aStatus, const CMsvEntrySelection& aSelection);
	
	CMsvOperation* ViewL(TRequestStatus& aStatus);
	CMsvOperation* ViewL(TRequestStatus& aStatus, const CMsvEntrySelection& aSelection);
	
	CMsvOperation* ReplyL(TMsvId aDestination, TMsvPartList aPartList, TRequestStatus& aCompletionStatus);
	CMsvOperation* ForwardL(TMsvId aDestination, TMsvPartList aPartList, TRequestStatus& aCompletionStatus);

	void InvokeSyncFunctionL(TInt aFunctionId, const CMsvEntrySelection& aSelection, TDes8& aParameter);
	CMsvOperation* InvokeAsyncFunctionL(TInt aFunctionId, const CMsvEntrySelection& aSelection, TRequestStatus& aCompletionStatus, TDes8& aParameter);

protected:
	CMpgramMtmUi(CBaseMtm& aBaseMtm, CRegisteredMtmDll& aRegisteredMtmDll);
};
