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
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

public class UIDialog extends UIItem implements LangConstants {

	static final int COLOR_CHATS_ITEM_HIGHLIGHT_BG = 51;
	static final int COLOR_CHATS_ITEM_HIGHLIGHT_FG = 52;
	static final int COLOR_CHATS_ITEM_TITLE = 53;
	static final int COLOR_CHATS_ITEM_TEXT = 54;
	static final int COLOR_CHATS_ITEM_MEDIA = 55;
	static final int COLOR_CHATS_ITEM_SEPARATOR = 56;
	static final int COLOR_CHATS_ITEM_UNREAD_BG = 57;
	static final int COLOR_CHATS_ITEM_UNREAD_FG = 58;
	static final int COLOR_CHATS_ITEM_UNREAD_MUTED_BG = 59;

	String id;
	String title;
	String time;
	String text;
	String sender;
	boolean media;
	String unread;
	boolean silent;
	long date;
	String msgId;

	String titleRender;
	String textRender;
	String senderRender;
	int timeWidth;
	int senderWidth;
	int unreadWidth;
	
	Image image;
	boolean enableImage;
	boolean imageLoaded;
	int imageWidth;
	boolean showMessage;

	Font font;

	boolean compact;

	UIDialog(JSONObject dialog, boolean showMessage) {
		focusable = true;
		this.showMessage = showMessage;

		id = dialog.getString("id");

		JSONObject peer = MP.getPeer(id, false);
		title = MP.getName(peer, false);

		//noinspection AssignmentUsedAsCondition
		if ((enableImage = MP.loadAvatars)) {
			image = id.charAt(0) == '-' ? MP.chatDefaultImg : MP.userDefaultImg;
		}

		compact = MP.compactChats;

		if (showMessage) {
			silent = dialog.getBoolean("silent", peer.getBoolean("c", false) ?
					MP.muteBroadcasts : id.charAt(0) == '-' ? MP.muteChats : MP.muteUsers);

			int unreadCount = dialog.getInt("unread", 0);
			if (unreadCount != 0) unread = Integer.toString(unreadCount);

			JSONObject msg = dialog.getObject("msg", null);
			time = MP.localizeDate(date = msg.getLong("date"), 2);
			msgId = msg.getString("id");

			if (!peer.getBoolean("c", false)) {
				if (msg.getBoolean("out", false) && !id.equals(MP.selfId)) {
					sender = MP.L[LYou];
				} else if (id.charAt(0) == '-' && msg.has("from_id")) {
					sender = MP.getName(msg.getString("from_id"), true);
				}
			}

			if (msg.has("media")) {
				media = true;
				text = MP.L[LMedia];
			} else if (msg.has("fwd")) {
				media = true;
				text = MP.L[LForwardedMessage];
			} else if (msg.has("act")) {
				media = true;
				text = MP.L[LAction];
			} else {
				text = msg.getString("text");
			}
		}
	}

	void paint(Graphics g, int x, int y, int w) {
		int h = contentHeight;
		if (focus) {
			g.setColor(MPCanvas.colors[COLOR_CHATS_ITEM_HIGHLIGHT_BG]);
			g.fillRect(0, y, w, h);
			g.setColor(MPCanvas.colors[COLOR_CHATS_ITEM_HIGHLIGHT_FG]);
		}

		int fontHeight = MP.getFontHeight(font);
		g.setFont(font);

		int tx = 4;
		
		if (enableImage) {
			if (image != null) g.drawImage(image, x + tx, y + ((h - imageWidth) >> 1), 0);
			tx += imageWidth + 4;
		}

		if (title != null) {
			String title = titleRender;
			if (title == null) {
				titleRender = title = UILabel.ellipsis(this.title, font, w - 8 - tx - timeWidth);
			}
			if (!focus) g.setColor(MPCanvas.colors[COLOR_CHATS_ITEM_TITLE]);
			g.drawString(title, x + tx, y + (compact ? 4 : 6), 0);
		}
		if (time != null) {
			if (!focus) g.setColor(MPCanvas.colors[COLOR_CHATS_ITEM_TEXT]);
			g.drawString(time, w - timeWidth - 4, y + (compact ? 4 : 6), 0);
		}

		if (!compact) {
			if (sender != null) {
				String sender = senderRender;
				if (sender == null) {
					senderRender = sender = UILabel.ellipsis(this.sender, font, (w - tx) >> 1).concat(": ");
					senderWidth = font.stringWidth(sender);
				}
				if (!focus) g.setColor(MPCanvas.colors[focus ? COLOR_CHATS_ITEM_HIGHLIGHT_FG : COLOR_CHATS_ITEM_MEDIA]);
				g.drawString(sender, x + tx, y + fontHeight + 10, 0);
				tx += senderWidth;
			}

			if (unread != null) {
				g.setColor(MPCanvas.colors[silent ? COLOR_CHATS_ITEM_UNREAD_MUTED_BG : COLOR_CHATS_ITEM_UNREAD_BG]);
				int uw = unreadWidth;
				g.fillRect(w - 8 - uw, y + fontHeight + 8, uw + 4, fontHeight + 4);

				g.setColor(MPCanvas.colors[COLOR_CHATS_ITEM_UNREAD_FG]);
				g.drawString(unread, w - 6 - uw, y + fontHeight + 10, 0);
			}

			if (text != null) {
				String text = textRender;
				if (text == null) {
					int uw = unreadWidth == 0 ? 0 : (unreadWidth + 8);
					textRender = text = UILabel.ellipsis(this.text, font, w - tx - 4 - uw);
				}
				g.setColor(MPCanvas.colors[focus ? COLOR_CHATS_ITEM_HIGHLIGHT_FG : media ? COLOR_CHATS_ITEM_MEDIA : COLOR_CHATS_ITEM_TEXT]);
				g.drawString(text, x + tx, y + fontHeight + 10, 0);
			}
		}

		if (next != null) {
			g.setColor(MPCanvas.colors[COLOR_CHATS_ITEM_SEPARATOR]);
			g.drawLine(x, y + h - 1, w, y + h - 1);
		}
	}

	public synchronized int layout(int width) {
		if (!layoutRequest && layoutWidth == width) {
			return contentHeight;
		}
		contentWidth = layoutWidth = width;

		titleRender = null;
		textRender = null;

		font = MP.chatsListFontSize < 2 ? MP.smallPlainFont : MP.medPlainFont;
		int fontHeight = MP.getFontHeight(font);

		if (time != null) {
			timeWidth = font.stringWidth(time);
		}

		if (unread != null) {
			unreadWidth = font.stringWidth(unread);
		}

		if (enableImage) {
			MP.avatarSize = MP.canvasAvatarSize = imageWidth = compact ? fontHeight : (fontHeight * 2);
		}
		return contentHeight = (fontHeight + 8) * (compact ? 1 : 2);
	}

	boolean action() {
		if (unread != null && Integer.parseInt(unread) < MP.messagesLimit) {
			((MPCanvas) container).removeCommand(MP.markAsReadCmd);
			unread = null;
			textRender = null;
			unreadWidth = 0;
		}

		((ChatsCanvas) container).select(this);
		return true;
	}

	boolean tap(int x, int y, boolean longTap) {
		if (longTap) {
			if (!showMessage || unread == null) return false;
			((MPCanvas) container).showMenu(this, new int[] {
					LMarkAsRead,
					Integer.MIN_VALUE
			});
			return true;
		}
		return action();
	}

	void menuAction(int option, boolean selected) {
		if (option == LMarkAsRead && unread != null) {
			((MPCanvas) container).removeCommand(MP.markAsReadCmd);
			unread = null;
			textRender = null;
			unreadWidth = 0;
			MP.midlet.start(MP.RUN_MARK_AS_READ, new String[] { id, msgId } );
		}
	}

	boolean grabFocus(int dir) {
		if (unread != null) ((MPCanvas) container).addCommand(MP.markAsReadCmd);
		return super.grabFocus(dir);
	}

	void lostFocus() {
		((MPCanvas) container).removeCommand(MP.markAsReadCmd);
		super.lostFocus();
	}

}
//#endif
