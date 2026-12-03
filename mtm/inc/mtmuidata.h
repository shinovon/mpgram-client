/*
Copyright (c) 2026 Arman Jussupgaliyev
*/

#include <e32base.h>
#include <mtudcbas.h>

class CMpgramMtmUiData : public CBaseMtmUiData
{
public:
	IMPORT_C static CMpgramMtmUiData* NewL(CRegisteredMtmDll& aRegisteredDll);
	~CMpgramMtmUiData();
	virtual void PopulateArraysL();
	virtual void GetResourceFileName(TFileName& aFileName) const;
	
	virtual TInt OperationSupportedL(TInt aOperationId, const TMsvEntry& aContext) const;
	virtual TInt QueryCapability(TUid aCapability, TInt& aResponse) const;

	virtual TBool CanEditEntryL(const TMsvEntry& aContext, TInt& aReasonResourceId) const;
	virtual TBool CanViewEntryL(const TMsvEntry& aContext, TInt& aReasonResourceId) const;
	virtual TBool CanOpenEntryL(const TMsvEntry& aContext, TInt& aReasonResourceId) const;
	virtual TBool CanCloseEntryL(const TMsvEntry& aContext, TInt& aReasonResourceId) const;
	virtual TBool CanDeleteFromEntryL(const TMsvEntry& aContext, TInt& aReasonResourceId) const;
	virtual TBool CanCopyMoveToEntryL(const TMsvEntry& aContext, TInt& aReasonResourceId) const;
	virtual TBool CanCopyMoveFromEntryL(const TMsvEntry& aContext, TInt& aReasonResourceId) const;
	virtual TBool CanReplyToEntryL(const TMsvEntry& aContext, TInt& aReasonResourceId) const;
	virtual TBool CanForwardEntryL(const TMsvEntry& aContext, TInt& aReasonResourceId) const;
	virtual TBool CanCreateEntryL(const TMsvEntry& aContext,TMsvEntry& aNewEntry, TInt& aReasonResourceId) const;
	virtual TBool CanDeleteServiceL(const TMsvEntry& aService, TInt& aReasonResourceId) const;
	virtual TBool CanCancelL(const TMsvEntry& aContext, TInt& aReasonResourceId) const;

	virtual HBufC* StatusTextL(const TMsvEntry& aContext) const;
	virtual const CBitmapArray& ContextIcon(const TMsvEntry& aContext,TInt aStateFlags) const;
	
private:
	CMpgramMtmUiData(CRegisteredMtmDll& aRegisteredDll);
};
