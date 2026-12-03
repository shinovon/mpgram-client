/*
Copyright (c) 2026 Arman Jussupgaliyev
*/

#include <apgcli.h>
#include <apgtask.h>
#include "mjavaregistry.h"
#include "launcher.h"

#define MJavaRegistry_CreateL 5

static void SetGlobalDataL(const TDesC& aName, const TDesC& aData) {
	TInt size = sizeof(TInt) + aData.Size();
	
	RChunk chunk;
	User::LeaveIfError(chunk.OpenGlobal(aName, EFalse));
	CleanupClosePushL(chunk);
	
	User::LeaveIfError(chunk.Adjust(size));
	
	TUint8* base = chunk.Base();
	*reinterpret_cast<TInt*>(base) = aData.Length();
	TUint16* destBuf = reinterpret_cast<TUint16*>(base + sizeof(TInt));
	TInt len = (chunk.Size() - sizeof(TInt)) / sizeof(TUint16);
	
	TPtr dest(destBuf, len);
	dest.Copy(aData);
	
	CleanupStack::PopAndDestroy(); // chunk
}

static void LaunchJrt2L(const TDesC& aFile) {
	HBufC* buf = HBufC::NewLC(110 + aFile.Length());
	TPtr des(buf->Des());
	des.Append(_L("midlet-name=MPGram;midlet-vendor=nnproject;midlet-n=1;launchfrom=mtm;url=file:"));
	des.Append(aFile);

	RProcess process;
	CleanupClosePushL(process);
	User::LeaveIfError(process.Create(_L("javalauncher.exe"), des));
	
	TRequestStatus status;
	process.Logon(status);
	process.Resume();
	User::WaitForRequest(status);
	
	TInt reason = process.ExitReason();
	if (reason != 0) User::Leave(reason);
	
	CleanupStack::PopAndDestroy(); // process
	CleanupStack::PopAndDestroy(); // buf
}

void LaunchL(const TDesC& aFile) {
	TRAPD(err, LaunchJrt2L(aFile));
	if (err != KErrNone) {
		RLibrary lib;
		User::LeaveIfError(lib.Load(_L("javaregistry.dll")));
		CleanupClosePushL(lib);
			
		void* func = (void*) lib.Lookup(MJavaRegistry_CreateL);
		if (!func) User::Leave(KErrNotSupported);
		
		MJavaRegistry* registry = ((MJavaRegistry* (*)(void))func)();
		User::LeaveIfNull(registry);
		CleanupReleasePushL(*registry);
		
		MJavaRegistrySuiteEntry* suite = registry->SuiteEntryL(_L("MPGram"), _L("nnproject"));
		MJavaRegistryMIDletEntry* midlet = suite->MIDletByNumberL(1);
		
		RWsSession ws;
		User::LeaveIfError(ws.Connect());
		CleanupClosePushL(ws);
		
		TApaTaskList tasklist(ws);
		TApaTask task = tasklist.FindApp(midlet->UidL());
		
		if (task.Exists()) {
			HBufC* buf = HBufC::NewLC(20 + aFile.Length());
			TPtr des(buf->Des());
			des.Append(_L("file:"));
			des.Append(aFile);
			SetGlobalDataL(_L("MIDP2Data.mpgram_launchUrl"), des);
			CleanupStack::PopAndDestroy(); // buf
			
			task.BringToForeground();
		} else {
			HBufC* buf = HBufC::NewLC(40 + aFile.Length());
			TPtr des(buf->Des());
			des.Append(_L("MPGram;nnproject;1;-Durl=file:"));
			des.Append(aFile);
			
			RProcess process;
			CleanupClosePushL(process);
			User::LeaveIfError(process.Create(_L("midp2launcher.exe"), des));
			
			TRequestStatus status;
			process.Logon(status);
			process.Resume();
			User::WaitForRequest(status);
			
			TInt reason = process.ExitReason();
			if (reason != 0) User::Leave(reason);
			
			CleanupStack::PopAndDestroy(); // process
			CleanupStack::PopAndDestroy(); // buf
		}

		CleanupStack::PopAndDestroy(); // ws
		CleanupStack::PopAndDestroy(); // registry
		CleanupStack::PopAndDestroy(); // lib
	}
}
