/*
Copyright (c) 2026 Arman Jussupgaliyev

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
*/
//#ifndef NO_CHAT_CANVAS
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Form;
import java.util.Hashtable;

public class ChatsCanvas extends MPCanvas {

	static final int COLOR_CHATS_BG = 50;

	int limit = MP.chatsLimit;
	int folder = -1;
	long offsetDate;

	Hashtable table;
	int pinnedCount;
	String peerId, msgId;
	String text;
	UIMessage[] msgs;
	boolean noAvas;
	boolean file;

	// main mode
	ChatsCanvas(String title, int folder) {
		super();
		this.folder = folder;

		setTitle(title);
		setCommandListener(MP.midlet);
		addCommand(MP.backCmd);
		addCommand(MP.foldersCmd);
		addCommand(MP.refreshCmd);
		addCommand(MP.markAsReadCmd);

		if (!touch && !MP.noSelectCommand && (getWidth() > 176 || MP.series40)) {
			addCommand(MP.canvasOkCmd);
		}
	}

	// forward message mode
	public ChatsCanvas(String peerId, String msgId) {
		super();
		setTitle(MP.L[LForwardTo_Title]);
		setCommandListener(MP.midlet);
		this.folder = 0;
		this.peerId = peerId;
		this.msgId = msgId;
		addCommand(MP.archiveCmd);
		addCommand(MP.cancelCmd);

		if (!touch && !MP.noSelectCommand && (getWidth() > 176 || MP.series40)) {
			addCommand(MP.canvasOkCmd);
		}
	}

	// forward messages
	public ChatsCanvas(String peerId, UIMessage[] msgs) {
		super();
		setTitle(MP.L[LForwardTo_Title]);
		setCommandListener(MP.midlet);
		this.folder = 0;
		this.peerId = peerId;
		this.msgId = "";
		this.msgs = msgs;
		addCommand(MP.archiveCmd);
		addCommand(MP.cancelCmd);

		if (!touch && !MP.noSelectCommand && (getWidth() > 176 || MP.series40)) {
			addCommand(MP.canvasOkCmd);
		}
	}

	// share mode
	public ChatsCanvas(String text, boolean file) {
		super();
		setTitle(MP.L[LShare_Title]);
		setCommandListener(MP.midlet);
		this.folder = 0;
		this.text = text;
		this.file = file;
		addCommand(MP.archiveCmd);
		addCommand(MP.cancelCmd);

		if (!touch && !MP.noSelectCommand && (getWidth() > 176 || MP.series40)) {
			addCommand(MP.canvasOkCmd);
		}
	}

	boolean loadInternal(Thread thread) throws Exception {
		table = new Hashtable();
		pinnedCount = 0;

		StringBuffer sb = new StringBuffer("getDialogs");
		if (limit != 0) {
			sb.append("&limit=").append(limit);
		}
		if (folder != -1) {
			sb.append("&f=").append(folder);
		}
		if (offsetDate != 0) {
			sb.append("&offset_date=").append(offsetDate);
		}

		JSONObject j = (JSONObject) MP.api(sb.toString());
		MP.fillPeersCache(j);

		if (thread != this.thread) throw MP.cancelException;

		JSONArray dialogs = j.getArray("dialogs");
		int l = dialogs.size();

		if (offsetDate != 0) {
			safeAdd(thread, new UIPageButton(1, false), false);
		}

		for (int i = 0; i < l && thread == this.thread; ++i) {
			JSONObject dialog = dialogs.getObject(i);
			String id = dialog.getString("id");

			UIDialog item = new UIDialog(dialog, msgId == null);
			table.put(id, item);

			if (dialog.getBoolean("pin", false))
				++pinnedCount;

			safeAdd(thread, item, !touch && i == 0);
			if (MP.loadAvatars && !noAvas) MP.queueAvatar(id, item);
		}

		if ((folder == -1 || folder == 0 || folder == 1)
				&& l >= limit && j.getInt("count", 0) > limit) {
			safeAdd(thread, new UIPageButton(-1, false), false);
		}
		return true;
	}

	void changeFolder(int folderId, String title) {
		cancel();
		setTitle(title.concat(" - mpgram"));
//		offsetDate = 0;
		folder = folderId;
		MP.midlet.start(MP.RUN_LOAD_FORM, this);
	}

	void markAsRead() {
		if (focusedItem instanceof UIDialog) {
			focusedItem.menuAction(LMarkAsRead);
		}
	}

	void select(UIDialog dialog) {
		String id = dialog.id;

		if (msgId != null) {
			// forward
			MP.deleteFromHistory(this);
			if (MP.current instanceof ChatCanvas && id.equals(((ChatCanvas) MP.current).id)) {
				((ChatCanvas) MP.current).startForward(peerId, msgId, msgs);
				return;
			}
			if (msgs != null) {
				MP.openLoad(new ChatCanvas(id, 0, msgs));
				return;
			}
			MP.openLoad(new ChatCanvas(id, 0, peerId, msgId));
			return;
		}

		if (text != null) {
			MP.deleteFromHistory(this);
			if (!(MP.current instanceof ChatCanvas) || !id.equals(((ChatCanvas) MP.current).id)) {
				MP.openChat(id, -1);
//				MP.openLoad(new ChatCanvas(id, 0, text));
//			} else {
//				((ChatCanvas) MP.current).startText(text);
			}

			String text = null;
			String file = null;
			if (this.file) {
				file = this.text;
			} else {
				text = this.text;
			}

			MP.display(MP.writeForm(id, null, text, null, null, null, file));
			return;
		}

		MP.openChat(id, -1);
	}

	protected boolean handleKey(int key, int game) {
		if (key == Canvas.KEY_NUM2 || key == Canvas.KEY_NUM8) {
			int dir = key == Canvas.KEY_NUM2 ? -1 : 1;
//			if (reverse) dir = -dir;
			focusItem(null, 0);
			focusedItem = scrollCurrentItem = scrollTargetItem = null;
			scrollTo(scroll + ((clipHeight * 7 / 8) * dir));
			queueRepaint();
			return true;
		}
		if (this != MP.chatsList) {
			return false;
		}
		if (key == Canvas.KEY_NUM1) {
			MP.midlet.commandAction(MP.searchChatsCmd, this);
			return true;
		}
		if (key == Canvas.KEY_NUM3) {
			MP.midlet.commandAction(MP.foldersCmd, this);
			return true;
		}
		if (key == Canvas.KEY_NUM4) {
			MP.midlet.commandAction(MP.contactsCmd, this);
			return true;
		}
		if (key == Canvas.KEY_NUM6) {
			MP.midlet.commandAction(MP.refreshCmd, this);
			return true;
		}
		if (key == Canvas.KEY_NUM9) {
			MP.midlet.commandAction(MP.openLinkCmd, this);
			return true;
		}
		if (key == Canvas.KEY_STAR) {
			// shortcuts help
			Form f = new Form(MP.L[LShortcuts_Title]);
			f.addCommand(MP.backCmd);
			f.setCommandListener(MP.midlet);
			f.append(MP.L[LDialogsShortcutsHelp]);
			MP.display(f);
			return true;
		}
		return false;
	}

	void shown() {
		if (firstItem == null)
			return;
		if (touch && focusedItem != null) {
			focusItem(null, 0);
			queueRepaint();
		}
		if (!finished || noAvas || !MP.loadAvatars)
			return;
		UIItem item = firstItem;
		do {
			if (!(item instanceof UIDialog)
					|| !((UIDialog) item).enableImage || ((UIDialog) item).imageLoaded) continue;
			MP.queueAvatar(((UIDialog) item).id, item);
		} while ((item = item.next) != null);
	}

	void cancel() {
		offsetDate = 0;
		super.cancel();
	}

	void paginate(int dir) {
		long date = 0;
		if (dir == -1) {
			UIItem item = lastItem;
			if (item == null) return;

			do {
				if (item instanceof UIDialog) {
					date = ((UIDialog) item).date;
					break;
				}
			} while ((item = item.prev) != null);
			if (date == 0) return;
		}

		cancel();
		focusItem(null, 0);
		firstItem = lastItem = null;
		kineticScroll = scroll = 0;
		offsetDate = date;

		MP.openLoad(this);
	}
}
//#endif
