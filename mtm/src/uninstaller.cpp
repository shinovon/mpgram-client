/*
Copyright (c) 2026 Arman Jussupgaliyev
*/

#include <e32base.h>
#include <msvapi.h>

class TDummyObserver: public MMsvSessionObserver
{
public:
	void HandleSessionEventL(TMsvSessionEvent, TAny*, TAny*, TAny*) {}
};

static void MainL()
{
	CActiveScheduler* scheduler = new (ELeave) CActiveScheduler;
	CleanupStack::PushL(scheduler);
	CActiveScheduler::Install(scheduler); 
	    
	TDummyObserver observer;
	CMsvSession* session = CMsvSession::OpenSyncL(observer);
	CleanupStack::PushL(session);
	
	TInt err = session->DeInstallMtmGroup(_L("c:\\resource\\messaging\\mtm\\mpgrammtm.rsc"));
	if (err != KErrNone && err != KErrNotFound) {
		User::Leave(err);
	}
	
	CleanupStack::PopAndDestroy(); // session
	CleanupStack::PopAndDestroy(); // scheduler
}

TInt E32Main()
{
	CTrapCleanup* cleanup = CTrapCleanup::New();
	
	TRAPD(err, MainL());
	
	
	delete cleanup;
	return err;
}
