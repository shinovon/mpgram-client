/*
Copyright (c) 2025-2026 Arman Jussupgaliyev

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
import javax.microedition.lcdui.*;
import java.util.Vector;

public class UIMessage extends UIItem implements LangConstants, Constants {

	// colors enum
	static final int COLOR_MESSAGE_BG = 20;
	static final int COLOR_MESSAGE_OUT_BG = 21;
	static final int COLOR_MESSAGE_FG = 22;
	static final int COLOR_MESSAGE_LINK = 23;
	static final int COLOR_MESSAGE_LINK_FOCUS = 24;
	static final int COLOR_MESSAGE_SENDER = 25;
	static final int COLOR_MESSAGE_ATTACHMENT_BORDER = 26;
	static final int COLOR_MESSAGE_ATTACHMENT_TITLE = 27;
	static final int COLOR_MESSAGE_ATTACHMENT_SUBTITLE = 28;
	static final int COLOR_MESSAGE_ATTACHMENT_FOCUS_BG = 29;
	static final int COLOR_MESSAGE_OUT_ATTACHMENT_FOCUS_BG = 48;
	static final int COLOR_MESSAGE_COMMENT_BORDER = 30;
	static final int COLOR_MESSAGE_IMAGE = 31;
	static final int COLOR_MESSAGE_FOCUS_BORDER = 32;
	static final int COLOR_MESSAGE_TIME = 33;
	static final int COLOR_MESSAGE_OUT_TIME = 34;
	static final int COLOR_ACTION_BG = 35;
	static final int COLOR_MESSAGE_OUT_READ = 36;
	static final int COLOR_MESSAGE_VOICE_WAVEFORM = 37;
	static final int COLOR_MESSAGE_MONOSPACE_TEXT = 38;
	static final int COLOR_MESSAGE_SPOILER_TEXT = 39;
	static final int COLOR_MESSAGE_POLL_LINE = 40;
	static final int COLOR_MESSAGE_POLL_VOTE_BUTTON = 41;
	static final int COLOR_MESSAGE_POLL_VOTE_BUTTON_INACTIVE = 42;
	static final int COLOR_MESSAGE_POLL_CHECKBOX = 43;
	static final int COLOR_MESSAGE_OUT_POLL_LINE = 44;
	static final int COLOR_MESSAGE_OUT_POLL_VOTE_BUTTON = 45;
	static final int COLOR_MESSAGE_OUT_POLL_CHECKBOX = 46;
	static final int COLOR_MESSAGE_OUT_POLL_VOTE_BUTTON_INACTIVE = 47;

	static final int STYLE_MESSAGE_FILL = 0;
	static final int STYLE_MESSAGE_ROUND = 1;
	static final int STYLE_MESSAGE_BORDER = 2;

	private static final int MAX_WIDTH = 440;
	private static final int MARGIN_TOP = 1;
	private static final int MARGIN_WIDTH = 2;
	private static final int MARGIN_SIDE = 10;
	private static final int PADDING_WIDTH = 4;
	private static final int PADDING_HEIGHT = 4;
	private static final int TIME_PADDING_WIDTH = 2;
	private static final int TIME_PADDING_HEIGHT = 1;
	private static final int DATE_PADDING_HEIGHT = 2;
	private static final int DATE_MARGIN_HEIGHT = 1;
	private static final int SPACE_HEIGHT = 4;
	private static final int READ_WIDTH = 20;
	private static final int BUTTON_GRID_HGAP = 1;
	private static final int BUTTON_GRID_VGAP = 1;
	private static final int BUTTON_PADDING_WIDTH = 6;
	private static final int BUTTON_PADDING_HEIGHT = 6;

	private static final int FOCUS_SENDER = 0;
	private static final int FOCUS_FORWARD = 1;
	private static final int FOCUS_REPLY = 2;
	private static final int FOCUS_MEDIA = 3;
	private static final int FOCUS_TEXT = 4;
	private static final int FOCUS_REPLY_MARKUP = 5;
	private static final int FOCUS_COMMENT = 6;

	UILabel text;
	String origText;

	UIItem focusChild;
	int subFocusCurrent = -1;
	int[] subFocus = new int[8];
	int subFocusLength;
	int[] touchZones = new int[31]; /* [x1, y1, x2, y2, action], ..., Integer.MIN_VALUE */
	boolean selected;

	int id;
	boolean out;
	boolean edited;
	String name;
	String fromId;
	boolean action;
	long date;
	String commentPeer;
	int commentRead;
	String peerId;
	boolean read;

	boolean fwd, reply, media, photo, sticker, animatedSticker;
	String replyName, replyText, replyPrefix;
	String commentsText;
	String mediaTitle, mediaSubtitle;
	boolean mediaPlayable, mediaDownload, mediaThumb;
	String mediaFileName, mediaUrl;
	String forwardName;
	String fwdFromId, fwdPeer;
	int fwdMsgId;
	String replyPeer;
	int replyMsgId;
	int photoRawWidth, photoRawHeight;
	long fileSize;
	boolean voice;
	boolean audio;
	byte[] waveform, waveformRender;
	int audioDuration;
	boolean poll;
	String pollId;

	String time, nameRender, dateRender;
	String replyNameRender, replyTextRender, forwardRender;
	String mediaTitleRender, mediaSubtitleRender;
	String reactsText;
	int timeWidth, dateWidth, senderWidth, replyPrefixWidth, forwardNameWidth;
	int mediaRenderHeight;
	boolean showDate, hideName, timeBreak, space, showReadMark;
	int forwardedFromWidth;
	int photoRenderWidth, photoRenderHeight;

	Image mediaImage;

	boolean updateColors;
	int focusDir = 1;
	private boolean imageQueued;

	String[][][] replyMarkup;
	Object[][] replyMarkupRender;
	int replyMarkupHeight, replyMarkupPos, replyMarkupButtonHeight;
	Object focusedButton;
	int focusedButtonRow, focusedButtonCol;

	boolean pollClosed, pollPublic, pollMulti, pollQuiz, pollVoted, pollCalculated;
	int pollVoters, pollOptionsNum, pollX, pollY;
	String[] pollOptionsText;
	String[] pollOptionsTextRender;
	int[] pollOptionsNumbers;
	boolean[] pollSelected;
	String pollResults;
	int focusedPollOption;

	UIMessage(JSONObject message, ChatCanvas chat) {
		focusable = true;

		date = message.getLong("date");
		id = message.getInt("id");
		fromId = message.has("from_id") ? message.getString("from_id") : chat.id;
		out = (!chat.broadcast && chat.mediaFilter == null) && (message.getBoolean("out", false)
				|| (fromId.equals(MP.selfId)) && (!chat.selfChat || !message.has("fwd")));
		hideName = chat.selfChat || chat.user || out || chat.mediaFilter != null;
		space = chat.broadcast;
		name = out && !chat.broadcast ? MP.L[LYou] : MP.getName(fromId, true).trim();
		dateRender = MP.localizeDate(date, 0);
		dateWidth = MP.smallBoldFont.stringWidth(dateRender);
		peerId = chat.id;
		showReadMark = out && !chat.selfChat;

		//noinspection AssignmentUsedAsCondition
		if ((action = message.has("act"))) {
			JSONObject act = message.getObject("act");
			String type = act.getString("_");
			String user = act.getString("user", null);

			UILabel label = new UILabel();
			label.color = ChatCanvas.colors[COLOR_MESSAGE_FG];
			label.linkColor = ChatCanvas.colors[COLOR_MESSAGE_FG];
			label.bgColor = ChatCanvas.colors[COLOR_ACTION_BG];
			label.focusColor = ChatCanvas.colors[COLOR_MESSAGE_LINK_FOCUS];
			label.monospaceColor = ChatCanvas.colors[COLOR_MESSAGE_MONOSPACE_TEXT];
			label.spoilerColor = ChatCanvas.colors[COLOR_MESSAGE_SPOILER_TEXT];
//			label.background = true;
			label.center = true;

			String t/* = null*/;
			l: {
				if ("ChatCreate".equals(type)) {
					t = MP.L[LGroupCreated_Action];
				} else if ("ChannelCreate".equals(type)) {
					t = MP.L[LChannelCreated_Action];
				} else if ("ChatEditPhoto".equals(type)) {
					t = MP.L[LPhotoUpdated_Action];
				} else if ("HistoryClear".equals(type)) {
					t = MP.L[LChatHistoryCleared_Action];
				} else if ("ChatEditTitle".equals(type)) {
					t = MP.L[LNameChanged_Action].concat(act.getString("t", ""));
				} else {
					label.append(name, MP.smallBoldFont, T_ME.concat(fromId), 0);
					if ("PinMessage".equals(type)) {
						t = MP.L[LPinnedMessage_Action];
					} else if ("ChatJoinedByLink".equals(type)) {
						t = MP.L[LJoinedByLink_Action];
					} else if ("ChatJoinedByRequest".equals(type)) {
						t = MP.L[LJoinedByRequest_Action];
					} else {
						if ("ChatAddUser".equals(type) || "ChatDeleteUser".equals(type)) {
							if (fromId.equals(user)) {
								t = MP.L["ChatAddUser".equals(type) ? LJoined_Action : LLeft_Action];
							} else {
								label.append(MP.L["ChatAddUser".equals(type) ? LAdded_Action : LRemoved_Action], MP.smallPlainFont, null, 0);
								label.append(" ", MP.smallPlainFont, null, 0);
								label.append(MP.getName(user, false), MP.smallBoldFont, T_ME.concat(user), 0);
								break l;
							}
						} else {
							label.append(MP.L[LAction], MP.smallPlainFont, null, 0);
							break l;
						}
					}
				}

				if (t != null) {
					label.append(t, MP.smallPlainFont, null, 0);
				}
			}
			label.container = this;
			this.text = label;
			subFocusCurrent = 0;
			subFocus[0] = FOCUS_TEXT;
			subFocusLength = 1;

			return;
		}

		init(message, chat);

		StringBuffer sb = new StringBuffer();
		sb.setLength(0);
		time = MP.appendTime(sb, date).toString();
		timeWidth = MP.smallPlainFont.stringWidth(time);
	}

	private void resetMessage() {
		subFocusCurrent = -1;
		layoutWidth = 0;
		focusedButton = null;
		replyMarkup = null;
		replyMarkupRender = null;
		reactsText = null;
		waveform = null;
		mediaTitle = null;
		mediaTitleRender = null;
		mediaSubtitle = null;
		mediaSubtitleRender = null;
		text = null;
		origText = null;
		media = false;
		mediaUrl = null;
		mediaDownload = false;
		mediaPlayable = false;
	}

	private void init(JSONObject message, ChatCanvas chat) {
		resetMessage();

		int order = 0;

		if (!out && !hideName && !action) {
			subFocus[order++] = FOCUS_SENDER;
		}

		if (chat.mediaFilter == null) {
			edited = message.has("edit");
			// forwarded from... label
			if (message.has("fwd")) {
				fwd = true;
				JSONObject fwd = message.getObject("fwd");
				String t/* = null*/;
				fwdFromId = fwd.getString("from_id", null);
				if ((t = fwd.getString("from_name", null)) == null) {
					t = MP.getName(fwdFromId, true);
				}
				if (t != null) t = t.trim();
				forwardName = t;
				forwardedFromWidth = chat.selfChat ? 0 : MP.smallPlainFont.stringWidth(MP.L[LForwardedFrom]);
				if (fwd.has("peer") && fwd.has("msg")) {
					fwdPeer = fwd.getString("peer");
					fwdMsgId = fwd.getInt("msg");
					subFocus[order++] = FOCUS_FORWARD;
				} else if (fwdFromId != null) {
					subFocus[order++] = FOCUS_FORWARD;
				}
			}

			// reply
			if (message.has("reply")) {
				JSONObject reply = message.getObject("reply");
				int topMsgId = chat.topMsgId;
				if (topMsgId == 0 || reply.getInt("id") != topMsgId) {
					if (reply.has("msg")) {
						this.reply = true;
						JSONObject replyMsg = reply.getObject("msg");
						JSONObject replyFwd;
						String t/* = null*/;
						if ((t = MP.getName(replyMsg.getString("from_id", null), true, true)) == null
								&& replyMsg.has("fwd") && (replyFwd = replyMsg.getObject("fwd")).getBoolean("s", false)) {
							if ((t = replyFwd.getString("from_name", null)) == null) {
								t = MP.getName(replyFwd.getString("from_id", null), true);
							}
						}
						replyName = t == null && chat.user ? (chat.selfChat ? MP.L[LYou] : chat.title) : t;
						if (replyMsg.has("media")) {
							String type = replyMsg.getObject("media").getString("type", null);
							t = MP.L[LMedia];
							if (type != null) {
								if ("photo".equals(type)) {
									t = MP.L[LPhoto];
								} else if ("document".equals(type)) {
//									t = MP.L[LVideo];
									t = MP.L[LFile];
								}
							}
							replyPrefix = t;
							replyPrefixWidth = MP.smallPlainFont.stringWidth(replyPrefix);
						}

						if (reply.has("quote")) {
							replyText = reply.getString("quote");
						} else if ((t = replyMsg.getString("text", null)) != null && t.length() != 0) {
							replyText = t;
						}
						replyPeer = reply.getString("peer", null);
						replyMsgId = reply.getInt("id", 0);
						if ((replyText != null || replyPrefix != null || replyName != null) && (replyMsgId != 0)) {
							subFocus[order++] = FOCUS_REPLY;
						}
					}
				}
			}
		}

		// media
		if (message.has("media")) {
			JSONObject media = message.getObject("media");
			if (!MP.showMedia || message.isNull("media")) {
				this.media = true;
				mediaTitle = MP.L[LMedia];
			} else {
				String t;
				String type = media.getString("type");
				if (type.equals("undefined")) {
					mediaTitle = MP.L[LMedia];
				} else if (type.equals("webpage")) {
					if ((t = media.getString("name", null)) != null && t.length() != 0) {
						mediaTitle = t;
					}
					if ((t = media.getString("title", null)) != null && t.length() != 0) {
						mediaSubtitle = t;
					}
					mediaUrl = media.getString("url");
				} else if (type.equals("document")) {
					t = media.getString("mime", null);
					if ((animatedSticker = "application/x-tgsticker".equals(t))
							|| ("image/webp".equals(t) && "sticker.webp".equals(media.getString("name", null)))) {
						sticker = true;
						if (MP.loadThumbs) {
							photoRawWidth = media.getInt("w", 0);
							photoRawHeight = media.getInt("h", 0);
							if (!MP.lazyLoading) loadImage();
						} else {
							mediaTitle = MP.L[LSticker];
						}
					} else {
						mediaDownload = true;
						audio = media.has("audio");
						mediaPlayable = "audio/midi".equals(t) ||
								audio && ("audio/mpeg".equals(t)
										|| "audio/aac".equals(t)

										/*|| "audio/m4a".equals(t)*/);
						mediaFileName = media.getString("name", null);
						StringBuffer sb = new StringBuffer();
						name: {
							if (media.has("audio")) {
								JSONObject audio = media.getObject("audio");
								if (audio.getBoolean("voice", false)) {
									int time = audio.getInt("time");
									sb.append(time / 60).append(':').append(MP.n(time % 60));
									audioDuration = time;
									mediaSubtitle = sb.toString();
									sb.setLength(0);

									if (chat.mediaFilter != null) {
										sb.append(name);
									} else if (audio.has("wave")) {
										JSONArray wave = audio.getArray("wave");
										int l;
										waveform = new byte[l = wave.size()];
										for (int i = 0; i < l; ++i) {
											waveform[i] = (byte) wave.getInt(i);
										}
									} else {
										sb.append(MP.L[LVoiceMessage]);
									}
									voice = true;
									break name;
								} else {
									if ((t = audio.getString("artist", null)) != null && t.length() != 0) {
										sb.append(t).append(" - ");
									}
									if ((t = audio.getString("title", null)) != null && t.length() != 0) {
										sb.append(t);
										break name;
									}
								}
							}
							if ((t = media.getString("name", null)) != null && t.length() != 0) {
								sb.append(t);
							}
						}
						mediaTitle = sb.toString();

						if (!media.isNull("size") && !voice) {
							sb.setLength(0);
							long size = fileSize = media.getLong("size");
							if (size >= 1024 * 1024) {
								size = (size * 100) / (1024 * 1024);
								sb.append(size / 100).append('.').append(size % 100).append(" MB");
							} else {
								size = (size * 100) / 1024;
								sb.append(size / 100).append('.').append(size % 100).append(" KB");
							}
							mediaSubtitle = sb.toString();
						}

						if (MP.loadThumbs && media.getBoolean("thumb", false)) {
							mediaThumb = true;
							if (!MP.lazyLoading) loadImage();
						}
					}
				} else if (type.equals("photo")) {
					mediaDownload = true;
					photo = true;
					if (MP.loadThumbs) {
						photoRawWidth = media.getInt("w", 0);
						photoRawHeight = media.getInt("h", 0);
						if (!MP.lazyLoading) loadImage();
					} else {
						mediaTitle = MP.L[LPhoto];
					}
				} else if (type.equals("poll")) {
					parsePoll(media);
				} else if (type.equals("geo")) {
					mediaTitle = MP.L[LGeo];
					mediaSubtitle = media.get("lat") + ", " + media.get("long");
				} else {
					mediaTitle = MP.L[LMedia];
				}
				this.media = true;
				if (!sticker) subFocus[order++] = FOCUS_MEDIA;
			}
		} else {
			this.media = false;
		}

		if (chat.mediaFilter == null) {
			// text
			String text = origText = message.getString("text", null);
			if (text != null && text.length() != 0) {
				UILabel label;
				if (MP.parseRichtext && message.has("entities")) {
					label = new UILabel(text, message.getArray("entities"));
				} else {
					label = new UILabel(text, MP.getFont(null), null);
				}
				label.color = ChatCanvas.colors[COLOR_MESSAGE_FG];
				label.linkColor = ChatCanvas.colors[COLOR_MESSAGE_LINK];
				label.focusColor = ChatCanvas.colors[COLOR_MESSAGE_LINK_FOCUS];
				label.monospaceColor = ChatCanvas.colors[COLOR_MESSAGE_MONOSPACE_TEXT];
				label.spoilerColor = ChatCanvas.colors[COLOR_MESSAGE_SPOILER_TEXT];
				if (label.focusable) subFocus[order++] = FOCUS_TEXT;
				label.container = this;
				this.text = label;
			} else {
				this.text = null;
			}

			// comments
			if (message.has("comments")) {
				JSONObject comments = message.getObject("comments");
				commentsText = MP.localizePlural(comments.getInt("count"), L_comment);
				commentPeer = comments.getString("peer");
				commentRead = comments.getInt("read", 0);
				subFocus[order++] = FOCUS_COMMENT;
			}

			if (message.has("reacts")) {
				JSONObject reacts = message.getObject("reacts");
				int reactsCount = reacts.getInt("count");
				if (reactsCount != 0) {
					reactsText = MP.localizePlural(reactsCount, L_react);
				}
			} else {
				reactsText = null;
			}

			// buttons
			if (message.has("markup")) {
				JSONArray markup = message.getArray("markup");
				int rows = markup.size();

				if (rows != 0) {
					subFocus[order++] = FOCUS_REPLY_MARKUP;

					this.replyMarkup = new String[rows][][];
					for (int i = 0; i < rows; ++i) {
						JSONArray markupRow = markup.getArray(i);
						int cols = markupRow.size();
						this.replyMarkup[i] = new String[cols][];

						for (int j = 0; j < cols; ++j) {
							JSONObject markupItem = markupRow.getObject(j);

							String t = markupItem.getString("text");
							if (markupItem.has("data")) {
								this.replyMarkup[i][j] = new String[] { t, "", markupItem.getString("data") };
							} else if (markupItem.has("url")) {
								this.replyMarkup[i][j] = new String[] { t, markupItem.getString("url") };
							} else {
								this.replyMarkup[i][j] = new String[] { t, null };
							}
						}
					}
				}
			}
			read = id <= chat.readOutboxId;
		}

		if (order == 1 && focus) {
			subFocus(subFocusCurrent = 0, 0);
		}
		subFocusLength = order;
	}

	private void parsePoll(JSONObject media) {
		if (media.has("text")) mediaTitle = media.getString("text");
		if (media.has("id")) pollId = media.getString("id");
		poll = true;
		pollCalculated = false;
		pollResults = null;
		pollClosed = media.getBoolean("closed", pollClosed);
		pollPublic = media.getBoolean("public", pollPublic);
		pollMulti = media.getBoolean("multi", pollMulti);
		pollQuiz = media.getBoolean("quiz", pollQuiz);
		pollVoters = media.getInt("voted", pollVoters);
		pollVoted = false;
		JSONArray options = media.getArray("options");
		int n = options.size();
		pollOptionsNum = n;

		String[] text = pollOptionsText != null && pollOptionsText.length == n << 1 ? pollOptionsText : new String[n << 1];
		int[] num = new int[n * 3];

		for (int i = 0; i < n; ++i) {
			JSONObject o = options.getObject(i);
			if (o.has("text")) text[i << 1] = o.getString("text");
			if (o.has("data")) text[(i << 1) | 1] = o.getString("data");

			num[i * 3] = o.getInt("voters", 0);
			num[i * 3 + 1] = (o.getBoolean("chosen", false) ? 1 : 0)
					| (o.getBoolean("correct", false) ? 2 : 0);
			num[i * 3 + 2] = 0;
			if (o.getBoolean("chosen", false)) {
				pollVoted = true;
			}
		}
		pollOptionsText = text;
		if (pollOptionsTextRender == null || pollOptionsTextRender.length == n << 1) {
			pollOptionsTextRender = new String[n << 1];
		}
		pollOptionsNumbers = num;
		if (pollMulti && (pollSelected == null || pollSelected.length != n)) {
			pollSelected = new boolean[n];
		}
		mediaSubtitle = pollClosed ? MP.L[LFinalResults] : pollPublic ? MP.L[LPoll] : MP.L[LAnonymousPoll];
		if (focusedPollOption >= pollOptionsNum || (focusedPollOption == -1 && !pollClosed && !pollVoted)) {
			focusedPollOption = 0;
		}
	}

	void paint(Graphics g, int x, int y, int w) {
		int h = contentHeight - replyMarkupHeight;
		if (selected || ((ChatCanvas) container).focusedMessage == id) {
			g.setColor(ChatCanvas.colors[ChatCanvas.COLOR_CHAT_HIGHLIGHT_BG]);
			g.fillRect(0, y, w, h);
		}
		if (space) {
			if (((ChatCanvas) container).reverse) y += SPACE_HEIGHT;
			h -= SPACE_HEIGHT;
		}

		if (dateRender != null) dateWidth = MP.smallBoldFont.stringWidth(dateRender);
		if (time != null) timeWidth = MP.smallPlainFont.stringWidth(time);

		// date
		if (showDate) {
			if (((ChatCanvas) container).reverse) {
				y += MARGIN_TOP;
				g.setColor(ChatCanvas.colors[COLOR_ACTION_BG]);
				g.setFont(MP.smallBoldFont);
				g.fillRect((((w - dateWidth)) >> 1) - 4, y, dateWidth + 8, MP.smallBoldFontHeight + DATE_PADDING_HEIGHT * 2);
				g.setColor(ChatCanvas.colors[COLOR_MESSAGE_FG]);
				g.drawString(dateRender, (w - dateWidth) >> 1, y += DATE_PADDING_HEIGHT, 0);
				y += DATE_MARGIN_HEIGHT + DATE_PADDING_HEIGHT + MP.smallBoldFontHeight;
			}
			h -= DATE_MARGIN_HEIGHT * 2 + DATE_PADDING_HEIGHT * 2 + MP.smallBoldFontHeight;
		}
		// chat action
		if (action) {
			if (text != null) {
				y += MARGIN_TOP;
				g.setColor(ChatCanvas.colors[COLOR_ACTION_BG]);
				g.fillRect(x + ((w - text.contentWidth) >> 1) - PADDING_WIDTH, y, text.contentWidth + PADDING_WIDTH, text.contentHeight + PADDING_HEIGHT * 2);
				if (updateColors) {
					updateColors = false;
					text.color = ChatCanvas.colors[COLOR_MESSAGE_FG];
					text.linkColor = ChatCanvas.colors[COLOR_MESSAGE_FG];
					text.bgColor = ChatCanvas.colors[COLOR_ACTION_BG];
					text.focusColor = ChatCanvas.colors[COLOR_MESSAGE_LINK_FOCUS];
					text.monospaceColor = ChatCanvas.colors[COLOR_MESSAGE_MONOSPACE_TEXT];
					text.spoilerColor = ChatCanvas.colors[COLOR_MESSAGE_SPOILER_TEXT];
				}
				text.paint(g, x, y + PADDING_HEIGHT, w);
			}
			return;
		}

		int cw = contentWidth;
		if (out && w < 900) {
			x += w - cw;
		}
		x += MARGIN_WIDTH + (out && w < 900 ? MARGIN_SIDE : 0);
		y += MARGIN_TOP;
		cw -= MARGIN_WIDTH * 2 + MARGIN_SIDE;
		h -= MARGIN_TOP;

		g.setColor(ChatCanvas.colors[out ? COLOR_MESSAGE_OUT_BG : COLOR_MESSAGE_BG]);
		boolean bg;
		//noinspection AssignmentUsedAsCondition
		if ((bg = (ChatCanvas.style[STYLE_MESSAGE_FILL] != 0 && (!sticker || commentsText != null)))) {
			g.fillRect(x, y, cw, h);
		}
		if (focus && focusChild == null && subFocusCurrent == -1 && focusDir != 0) {
			g.setColor(ChatCanvas.colors[COLOR_MESSAGE_FOCUS_BORDER]);
			g.drawRect(x, y, cw - 1, h - 1);
		} else if (!sticker) {
			if (ChatCanvas.style[STYLE_MESSAGE_BORDER] != 0) {
				g.drawRect(x, y, cw - 1, h - 1);
			} else if (ChatCanvas.style[STYLE_MESSAGE_ROUND] != 0 && !ChatCanvas.bg) {
				// fake rounding
				g.setColor(ChatCanvas.colors[ChatCanvas.COLOR_CHAT_BG]);
				g.drawLine(x, y, x, y);
				g.drawLine(x + cw - 1, y, x + cw - 1, y);
				if (out) g.drawLine(x, y + h - 1, x, y + h - 1);
				else g.drawLine(x + cw - 1, y + h - 1, x + cw - 1, y + h - 1);
			}
		}

		int rw = cw;
		cw -= PADDING_WIDTH * 2;
		int rx = x;
		x += PADDING_WIDTH;
		y += PADDING_HEIGHT;
//		cw -= PADDING;

		// name
		if (!hideName) {
			g.setColor(ChatCanvas.colors[COLOR_MESSAGE_SENDER]);
			g.setFont(MP.smallBoldFont);
			if (nameRender != null) g.drawString(nameRender, x, y, 0);
			if (focus && subFocusCurrent != -1 && subFocus[subFocusCurrent] == FOCUS_SENDER) {
				g.setColor(ChatCanvas.colors[COLOR_MESSAGE_LINK_FOCUS]);
				g.drawRect(x, y, senderWidth, MP.smallBoldFontHeight);
			}
			y += MP.smallBoldFontHeight;
		}

		// forward
		if (fwd) {
			g.setColor(ChatCanvas.colors[COLOR_MESSAGE_SENDER]);
			if (forwardedFromWidth != 0) {
				g.setFont(MP.smallPlainFont);
				g.drawString(MP.L[LForwardedFrom], x, y, 0);
			}

			if (forwardRender != null) {
				g.setFont(MP.smallBoldFont);
				g.drawString(forwardRender, x + forwardedFromWidth, y, 0);
				if (focus && subFocusCurrent != -1 && subFocus[subFocusCurrent] == FOCUS_FORWARD) {
					g.setColor(ChatCanvas.colors[COLOR_MESSAGE_LINK_FOCUS]);
					g.drawRect(x + forwardedFromWidth, y, forwardNameWidth, MP.smallBoldFontHeight);
				}
			}
			y += MP.smallBoldFontHeight;
		}

		// reply
		if (reply) {
			y += 2;
			g.setColor(ChatCanvas.colors[COLOR_MESSAGE_ATTACHMENT_BORDER]);
			int rh = MP.smallPlainFontHeight;
			if (replyName != null) {
				rh += MP.smallPlainFontHeight;
			}
			g.fillRect(x, y, 2, rh);
			if (focus && subFocusCurrent != -1 && subFocus[subFocusCurrent] == FOCUS_REPLY) {
				g.setColor(ChatCanvas.colors[out ? COLOR_MESSAGE_OUT_ATTACHMENT_FOCUS_BG : COLOR_MESSAGE_ATTACHMENT_FOCUS_BG]);
				g.fillRect(x + 2, y, cw - 4, rh);
			}
			int px = x + 6;
			if (replyNameRender != null) {
				g.setColor(ChatCanvas.colors[COLOR_MESSAGE_ATTACHMENT_TITLE]);
				g.setFont(MP.smallBoldFont);
				g.drawString(replyNameRender, px, y, 0);
				y += MP.smallBoldFontHeight;
			}
			if (replyPrefix != null) {
				g.setColor(ChatCanvas.colors[COLOR_MESSAGE_LINK]);
				g.setFont(MP.smallPlainFont);
				g.drawString(replyPrefix, px, y, 0);
				px += MP.smallPlainFontSpaceWidth + replyPrefixWidth;
			}
			if (replyTextRender != null) {
				g.setColor(ChatCanvas.colors[COLOR_MESSAGE_FG]);
				g.setFont(MP.smallPlainFont);
				g.drawString(replyTextRender, px, y, 0);
			}
			y += MP.smallPlainFontHeight;
			y += 2;
		}

		// media
		if (media) {
			if ((photo || sticker) && mediaTitle == null) {
				if (mediaImage == null) {
					if (!imageQueued && MP.lazyLoading) loadImage();
					g.setColor(ChatCanvas.colors[COLOR_MESSAGE_IMAGE]);
					g.fillRect(x, y + 1, photoRenderWidth, photoRenderHeight);
				} else {
					int clipX = g.getClipX(), clipY = g.getClipY(), clipW = g.getClipWidth(), clipH = g.getClipHeight();
					g.clipRect(x, y + 1, photoRenderWidth, photoRenderHeight);
					g.drawImage(mediaImage, x, y + 1, 0);
					g.setClip(clipX, clipY, clipW, clipH);
				}
				if (focus && !poll && subFocusCurrent != -1 && subFocus[subFocusCurrent] == FOCUS_MEDIA) {
					g.setColor(ChatCanvas.colors[out ? COLOR_MESSAGE_OUT_ATTACHMENT_FOCUS_BG : COLOR_MESSAGE_ATTACHMENT_FOCUS_BG]);
					g.drawRect(x, y + 1, photoRenderWidth, photoRenderHeight);
					g.setColor(ChatCanvas.colors[COLOR_MESSAGE_LINK_FOCUS]);
					g.drawRect(x + 1, y + 2, photoRenderWidth - 2, photoRenderHeight - 2);
				}
				y += photoRenderHeight + 2;
			} else {
				if (!poll) {
					int rh = mediaRenderHeight;
					g.setColor(ChatCanvas.colors[COLOR_MESSAGE_ATTACHMENT_BORDER]);
					g.fillRect(x, y, 2, rh);
					if (focus && subFocusCurrent != -1 && subFocus[subFocusCurrent] == FOCUS_MEDIA) {
						g.setColor(ChatCanvas.colors[out ? COLOR_MESSAGE_OUT_ATTACHMENT_FOCUS_BG : COLOR_MESSAGE_ATTACHMENT_FOCUS_BG]);
						g.fillRect(x + 2, y, cw - 4, rh);
					}
				}
				int px = x + 6;
				if (mediaThumb) {
					int s = MP.smallBoldFontHeight + MP.smallPlainFontHeight;
					if (mediaImage != null) {
						int clipX = g.getClipX(), clipY = g.getClipY(), clipW = g.getClipWidth(), clipH = g.getClipHeight();
						g.clipRect(px, y + 1, s - 2, s - 2);
						g.drawImage(mediaImage, px, y + ((s - mediaImage.getHeight()) >> 1), 0);
						g.setClip(clipX, clipY, clipW, clipH);
					} else {
						// TODO thumb placeholder
//						g.setColor(ChatCanvas.colors[COLOR_MESSAGE_IMAGE]);
//						g.fillRect(px, y, s, s);
						if (!imageQueued && MP.lazyLoading) loadImage();
					}
					px += s + 2;
				}
				if (waveformRender != null) {
					g.setColor(ChatCanvas.colors[COLOR_MESSAGE_VOICE_WAVEFORM]);
					int fh = MP.medBoldFontHeight;
					for (int i = 0; i < waveformRender.length; ++i) {
						int sh = waveformRender[i];
						g.fillRect(px + i * 2, y + ((fh - sh) >> 1), 1, sh);
					}
					y += fh;
				} else if (mediaTitleRender != null) {
					g.setColor(ChatCanvas.colors[poll ? COLOR_MESSAGE_FG : COLOR_MESSAGE_ATTACHMENT_TITLE]);
					g.setFont(MP.smallBoldFont);
					g.drawString(mediaTitleRender, poll ? x : px, y, 0);
					y += MP.smallBoldFontHeight;
				}
				if (mediaSubtitleRender != null) {
					g.setColor(ChatCanvas.colors[poll ? (out ? COLOR_MESSAGE_OUT_TIME : COLOR_MESSAGE_TIME) : COLOR_MESSAGE_ATTACHMENT_SUBTITLE]);
					g.setFont(MP.smallPlainFont);
					g.drawString(mediaSubtitleRender, poll ? x : px, y, 0);
					y += MP.smallPlainFontHeight;
				}
				if (poll) {
					y += 4;
					int l = pollOptionsNum;
					boolean results = pollClosed || pollVoted;
					for (int i = 0; i < l; ++i) {
						if (focus && subFocusCurrent != -1 && subFocus[subFocusCurrent] == FOCUS_MEDIA && focusedPollOption == i) {
							g.setColor(ChatCanvas.colors[out ? COLOR_MESSAGE_OUT_ATTACHMENT_FOCUS_BG : COLOR_MESSAGE_ATTACHMENT_FOCUS_BG]);
							g.fillRect(x, y, cw, 28 + MP.smallPlainFontHeight);
						}
						y += 12;
						if (!results) {
							if (pollMulti && pollSelected[i]) {
								g.setColor(ChatCanvas.colors[out ? COLOR_MESSAGE_OUT_POLL_VOTE_BUTTON : COLOR_MESSAGE_POLL_VOTE_BUTTON]);
								g.fillRect(px + 10, y, 17, 17);
							} else {
								g.setColor(ChatCanvas.colors[out ? COLOR_MESSAGE_OUT_POLL_CHECKBOX :COLOR_MESSAGE_POLL_CHECKBOX]);
								g.drawRect(px + 10, y, 17, 17);
							}
						}
						g.setColor(ChatCanvas.colors[COLOR_MESSAGE_FG]);
						g.setFont(MP.smallPlainFont);
						if (results) g.drawString(pollOptionsTextRender[(i << 1) | 1], px + pollX - 6, y, Graphics.TOP | Graphics.RIGHT);
						g.drawString(pollOptionsTextRender[i << 1], px + pollX, y, 0);
						y += MP.smallPlainFontHeight;

						y += 4;
						if (results && (pollOptionsNumbers[i * 3 + 1] & 1) != 0) {
							g.setColor(ChatCanvas.colors[out ? COLOR_MESSAGE_OUT_POLL_LINE : COLOR_MESSAGE_POLL_LINE]);
							g.fillRect(px + pollX - 17, y, 12, 12);
						}
						y += 4;
						if (results) {
							g.setColor(ChatCanvas.colors[out ? COLOR_MESSAGE_OUT_POLL_LINE :COLOR_MESSAGE_POLL_LINE]);
							g.fillRect(px + pollX, y, pollOptionsNumbers[i * 3 + 2], 4);
						}
						y += 4;

						y += 4;
					}
					y += 2;
					if (pollMulti && !results) {
						if (focus && subFocusCurrent != -1 && subFocus[subFocusCurrent] == FOCUS_MEDIA && focusedPollOption == pollOptionsNum) {
							g.setColor(ChatCanvas.colors[out ? COLOR_MESSAGE_OUT_ATTACHMENT_FOCUS_BG : COLOR_MESSAGE_ATTACHMENT_FOCUS_BG]);
							g.fillRect(x, y, cw, MP.smallBoldFontHeight);
						}
						g.setColor(ChatCanvas.colors[out ? COLOR_MESSAGE_OUT_POLL_VOTE_BUTTON : COLOR_MESSAGE_POLL_VOTE_BUTTON]);
						g.setFont(MP.smallBoldFont);
						g.drawString(MP.L[LVote], x + (cw >> 1), y, Graphics.TOP | Graphics.HCENTER);
						y += MP.smallBoldFontHeight;
					} else {
						g.setColor(ChatCanvas.colors[out ? COLOR_MESSAGE_OUT_TIME : COLOR_MESSAGE_TIME]);
						g.setFont(MP.smallPlainFont);
						g.drawString(pollResults, x + (cw >> 1), y, Graphics.TOP | Graphics.HCENTER);
						y += MP.smallBoldFontHeight;
					}
				}
				y += 2;
			}
		}

		// text
		if (text != null) {
			UILabel text = this.text;
			if (updateColors) {
				updateColors = false;
				text.color = ChatCanvas.colors[COLOR_MESSAGE_FG];
				text.linkColor = ChatCanvas.colors[COLOR_MESSAGE_LINK];
				text.focusColor = ChatCanvas.colors[COLOR_MESSAGE_LINK_FOCUS];
			}
			text.paint(g, x, y, cw);
			y += text.contentHeight;
		}

		// reacts
		if (reactsText != null) {
			g.setFont(MP.smallPlainFont);
			g.setColor(ChatCanvas.colors[COLOR_MESSAGE_LINK]);
			g.drawString(reactsText, x, y + MP.smallPlainFontHeight + PADDING_HEIGHT - TIME_PADDING_HEIGHT, Graphics.BOTTOM | Graphics.LEFT);
			y += MP.smallPlainFontHeight;
		}

		// time
		if (timeBreak) y += MP.smallPlainFontHeight;
		int mw = 0;
		if (showReadMark) {
			// TODO
			mw = READ_WIDTH;
			int ty = y - 10;
			int tx = rx + rw - mw - 2;
			if (read) {
				g.setColor(ChatCanvas.colors[COLOR_MESSAGE_OUT_READ]);
				g.fillTriangle(tx, ty, tx + 9, ty + 10, tx + 19, ty);
				g.setColor(ChatCanvas.colors[bg ? (out ? COLOR_MESSAGE_OUT_BG : COLOR_MESSAGE_BG) : ChatCanvas.COLOR_CHAT_BG]);
				g.fillTriangle(tx + 2, ty, tx + 9, ty + 10 - 2, tx + 19 - 2, ty);
			}
			tx -= 3;
			g.setColor(ChatCanvas.colors[COLOR_MESSAGE_OUT_READ]);
			g.fillTriangle(tx, ty, tx + 9, ty + 10, tx + 19, ty);
			g.setColor(ChatCanvas.colors[bg ? (out ? COLOR_MESSAGE_OUT_BG : COLOR_MESSAGE_BG) : ChatCanvas.COLOR_CHAT_BG]);
			g.fillTriangle(tx + 2, ty, tx + 9, ty + 10 - 2, tx + 19 - 2, ty);
			g.fillRect(tx, ty, 9, 6);
		}
		g.setColor(ChatCanvas.colors[sticker ? ChatCanvas.COLOR_CHAT_FG : out ? COLOR_MESSAGE_OUT_TIME : COLOR_MESSAGE_TIME]);
		g.setFont(MP.smallPlainFont);
		g.drawString(time, rx + rw - TIME_PADDING_WIDTH - mw, y + PADDING_HEIGHT - TIME_PADDING_HEIGHT, Graphics.BOTTOM | Graphics.RIGHT);
		if (edited) {
			g.drawString(MP.L[LEdited], rx + rw - timeWidth - MP.smallPlainFontSpaceWidth - TIME_PADDING_WIDTH - mw, y + PADDING_HEIGHT - TIME_PADDING_HEIGHT, Graphics.BOTTOM | Graphics.RIGHT);
		}

		y += PADDING_HEIGHT;

		// comment
		if (commentsText != null) {
			y += PADDING_HEIGHT;

			if (focus && subFocusCurrent != -1 && subFocus[subFocusCurrent] == FOCUS_COMMENT) {
				g.setColor(ChatCanvas.colors[COLOR_MESSAGE_ATTACHMENT_FOCUS_BG]);
				g.fillRect(rx, y, rw, PADDING_HEIGHT + MP.smallBoldFontHeight + 1);
			}

			g.setColor(ChatCanvas.colors[COLOR_MESSAGE_COMMENT_BORDER]);
			g.drawLine(rx, y, rx + rw - 1, y++);

			g.setFont(MP.smallBoldFont);
			g.setColor(ChatCanvas.colors[COLOR_MESSAGE_LINK]);
			g.drawString(commentsText, x, y, 0);
			y += PADDING_HEIGHT + MP.smallBoldFontHeight;
		}

		//y += MARGIN_BOTTOM;

		// buttons
		if (replyMarkupRender != null) {
			g.setFont(MP.smallBoldFont);
			y += 2;
			boolean focus = this.focus && subFocusCurrent != -1 && subFocus[subFocusCurrent] == FOCUS_REPLY_MARKUP;
			for (int j = 0; j < replyMarkupRender.length; j++) {
				Object[] btn = replyMarkupRender[j];
				String s = (String) btn[0];
				int[] pos = (int[]) btn[1];
				g.setColor(ChatCanvas.colors[COLOR_ACTION_BG]);
				g.fillRect(rx + pos[0], y + pos[1], pos[2], pos[3]);
				g.setColor(ChatCanvas.colors[COLOR_MESSAGE_FG]);
				g.drawString(s, rx + pos[0] + (pos[2] >> 1), y + pos[1] + BUTTON_PADDING_HEIGHT, Graphics.TOP | Graphics.HCENTER);
				if (focus && focusedButton == btn[2]) {
					g.setColor(ChatCanvas.colors[COLOR_MESSAGE_FOCUS_BORDER]);
					g.drawRect(rx + pos[0], y + pos[1], pos[2], pos[3]);
				}
			}
			y += replyMarkupHeight;
		}

		// date not reversed
		if (showDate && !((ChatCanvas) container).reverse) {
			y += DATE_MARGIN_HEIGHT;
			g.setColor(ChatCanvas.colors[COLOR_ACTION_BG]);
			g.setFont(MP.smallBoldFont);
			g.fillRect(x - PADDING_WIDTH + (w - dateWidth - x) >> 1, y, dateWidth + PADDING_WIDTH * 2, MP.smallBoldFontHeight + DATE_PADDING_HEIGHT * 2);
			g.setColor(ChatCanvas.colors[COLOR_MESSAGE_FG]);
			g.drawString(dateRender, x + (w - dateWidth - x) >> 1, y + DATE_PADDING_HEIGHT, 0);
//			y += DATE_MARGIN_HEIGHT + DATE_PADDING_HEIGHT + MP.smallBoldFontHeight;
		}
	}

	public int layout(int width) {
		if (container == null) {
			// FIXME race condition
			return 0;
		}
		if (!layoutRequest && layoutWidth == width) {
			return contentHeight;
		}
		int order = 0;
		layoutWidth = width;
		int h = MARGIN_TOP + PADDING_HEIGHT;
		int y = 0;
		// grouping
		if (container instanceof ChatCanvas) {
			ChatCanvas chat = ((ChatCanvas) container);
			boolean reverse = chat.reverse;

			date: {
				if (this.next != null && this.next instanceof UIMessage) {
					UIMessage next = (UIMessage) this.next;
					if (dateRender.equals(next.dateRender)) {
						showDate = false;
						break date;
					}
//				} else {
//					showDate = false;
//					break date;
				}
				showDate = true;
				int d = MARGIN_TOP + DATE_PADDING_HEIGHT * 2 + MP.smallBoldFontHeight;
				h += d;
				if (!reverse) y -= d;
			}
			if (!chat.broadcast && !action) {
				boolean group = false;
				if (this.next != null && this.next instanceof UIMessage) {
					UIMessage next = (UIMessage) this.next;
					if (fromId.equals(next.fromId) && date - next.date < 6 * 60) {
						group = true;
					}
				}
				space = !group;
				if (!reverse) {
					group = false;
					if (this.prev != null && this.prev instanceof UIMessage) {
						UIMessage prev = (UIMessage) this.prev;
						if (fromId.equals(prev.fromId) && prev.date - date < 6 * 60) {
							group = true;
						}
					}
				}
				hideName = hideName || (!showDate && group);
			}
			if (space && reverse) h += SPACE_HEIGHT;
		}
		// chat action
		if (action) {
//			h += MP.medPlainFontHeight;
			if (text != null) {
				text.y = h + y;
				h += text.layout(width);
			}

			touchZones[order] = Integer.MIN_VALUE;
			return contentHeight = h + PADDING_HEIGHT;
		}

		int minW = PADDING_WIDTH * 2 + MARGIN_WIDTH * 2 + MARGIN_SIDE, maxW = minW, lastW = minW;
		int cw = Math.min(MAX_WIDTH, width) - PADDING_WIDTH * 2 - MARGIN_WIDTH * 2 - MARGIN_SIDE;
		int x = MARGIN_WIDTH + PADDING_WIDTH;

		// sender
		if (!hideName) {
			nameRender = UILabel.ellipsis(name, MP.smallBoldFont, cw - PADDING_WIDTH * 2);
			senderWidth = MP.smallBoldFont.stringWidth(nameRender);
			maxW = Math.max(maxW, lastW = minW + senderWidth);

			touchZones[order ++] = x;
			touchZones[order ++] = h + y;
			touchZones[order ++] = x + senderWidth;
			touchZones[order ++] = (h += MP.smallBoldFontHeight) + y;
			touchZones[order ++] = FOCUS_SENDER;
		}

		// forward
		if (fwd) {
			forwardRender = UILabel.ellipsis(forwardName, MP.smallBoldFont, cw - PADDING_WIDTH * 2 - forwardedFromWidth);
			forwardNameWidth = MP.smallBoldFont.stringWidth(forwardRender);
			maxW = Math.max(maxW, lastW = minW + forwardNameWidth + forwardedFromWidth);

			int tx = x + forwardedFromWidth;
			touchZones[order ++] = tx;
			touchZones[order ++] = h + y;
			touchZones[order ++] = tx + forwardNameWidth;
			touchZones[order ++] = (h += MP.smallBoldFontHeight) + y;
			touchZones[order ++] = FOCUS_FORWARD;
		}

		// reply
		int rw = 0;
		if (reply) {
			int ry = h;
			if (replyName != null) {
				replyNameRender = UILabel.ellipsis(replyName, MP.smallBoldFont, cw - 10);
				h += MP.smallBoldFontHeight;
				maxW = Math.max(maxW, minW + MP.smallBoldFont.stringWidth(replyNameRender) + 10);
			}
			rw = 10;
			if (replyPrefix != null) {
				rw += replyPrefixWidth + MP.smallPlainFontSpaceWidth;
				maxW = Math.max(maxW, minW + replyPrefixWidth + 10);
			}
			if (replyText != null) {
				maxW = Math.max(maxW, minW + Math.min(120, MP.smallPlainFont.stringWidth(replyText))
						+ replyPrefixWidth + MP.smallPlainFontSpaceWidth + 10);
				// replyTextRender is calculated in last order
			}
			h += 4 + MP.smallPlainFontHeight;

			touchZones[order ++] = x + 2;
			touchZones[order ++] = ry + y;
			touchZones[order ++] = x + cw;
			touchZones[order ++] = h + y;
			touchZones[order ++] = FOCUS_REPLY;
		}

		int timeWidth = this.timeWidth + TIME_PADDING_WIDTH;
		boolean timeBreak = false;
		if (showReadMark) {
			timeWidth += READ_WIDTH;
		}
		if (edited) {
			timeWidth += MP.smallPlainFontSpaceWidth + MP.smallPlainFont.stringWidth(MP.L[LEdited]);
		}

		// media
		if (media) {
			if ((photo || sticker) && mediaTitle == null) {
				int pw, ph;
				if (mediaImage != null && Math.abs((ph = mediaImage.getHeight()) - photoRenderHeight) < 2) {
					pw = mediaImage.getWidth();
					if (pw > cw) {
						pw = cw;
						ph = (photoRawHeight * pw) / photoRawWidth;
					}
					// resize?
					photoRenderWidth = pw;
					photoRenderHeight = ph;
				} else if (photoRawHeight != 0) {
					int s = Math.min(cw, MP.photoSize);
					ph = MP.photoSize;
					pw = (photoRawWidth * ph) / photoRawHeight;
					if (pw > s) {
						pw = s;
						ph = (photoRawHeight * pw) / photoRawWidth;
					}
					photoRenderWidth = pw;
					photoRenderHeight = ph;
				} else {
					ph = pw = photoRenderWidth = photoRenderHeight = Math.min(cw, MP.photoSize);
				}
				maxW = Math.max(maxW, lastW = minW + pw);

				touchZones[order ++] = x;
				touchZones[order ++] = h + y;
				touchZones[order ++] = x + pw;
				touchZones[order ++] = (h += (ph) + 2) + y;
				touchZones[order ++] = FOCUS_MEDIA;
			} else {
				int mx = 10;
				if (mediaThumb) {
					mx += MP.smallBoldFontHeight + MP.smallPlainFontHeight + 2;
				}
				maxW = Math.max(maxW, lastW = minW + mx);
				int mh = 0;
				if (waveform != null) {
					final int sw = 2;
					int aw = cw - minW - mx;
					int l = waveform.length;
					int pw = l * sw;
					int fh = MP.medBoldFontHeight;
					byte[] res;
					if (aw == 0) {
						res = new byte[0];
					} else if (pw > aw) {
						res = new byte[aw /= sw];
						int d = l / aw, r = l % aw;
						int s = 0;

						for (int i = 0; i < aw; ++i) {
							int end = s + d + (i < r ? 1 : 0);
							if (end > l) end = l;

							int t = 0;
							while (s < end) {
								int v = waveform[s++];
								if (v > t) t = v;
							}

							t = ((t * fh) / 32);
							if ((t & 1) == 0) ++t;
							if (t < 1) t = 1;
							res[i] = (byte) t;
						}
					} else {
						res = new byte[l];
						for (int i = 0; i < l; ++i) {
							int t = ((waveform[i] * fh) / 32);
							if ((t % 2) == 0) ++t;
							if (t < 1) t = 1;
							res[i] = (byte) t;
						}
					}
					waveformRender = res;
					mh += fh;
					maxW = Math.max(maxW, Math.min(cw, minW + mx + pw));
				} else if (mediaTitle != null) {
					mediaTitleRender = UILabel.ellipsis(mediaTitle, MP.smallBoldFont, cw - mx);
					maxW = Math.max(maxW, lastW = minW + MP.smallBoldFont.stringWidth(mediaTitleRender) + mx);
					mh += MP.smallBoldFontHeight;
				}
				if (mediaSubtitle != null) {
					mediaSubtitleRender = UILabel.ellipsis(mediaSubtitle, MP.smallPlainFont, cw - mx);
					maxW = Math.max(maxW, lastW = minW + MP.smallBoldFont.stringWidth(mediaSubtitleRender) + mx);
					mh += MP.smallPlainFontHeight;
				}
				if (poll) {
					pollX = MP.smallPlainFont.stringWidth("100%") + 6;
					pollY = h + y + mh + 4;
					maxW = Math.max(maxW, lastW = minW + pollX + 200 + mx);
					mh += (MP.smallPlainFontHeight + 28) * pollOptionsNum + 6 + MP.smallBoldFontHeight;
				}

				touchZones[order ++] = x + 2;
				touchZones[order ++] = h + y;
				touchZones[order ++] = x + cw;
				touchZones[order ++] = (h += (mediaRenderHeight = mh) + 2) + y;
				touchZones[order ++] = FOCUS_MEDIA;
			}
		}

		// text
		if (text != null) {
			text.y = h + y - MARGIN_TOP - PADDING_HEIGHT;
			h += text.layout(cw - 6);
			int l = text.render.size();
			int tw;
			if (l != 0 && reactsText == null) {
				int[] pos = (int[]) ((Object[]) text.render.elementAt(l - 1))[3];
				tw = pos[0] + pos[2];
				if (!(timeBreak = tw + timeWidth >= cw)) {
					tw += timeWidth;
				}
				maxW = Math.max(maxW, minW + tw);
			}
			maxW = Math.max(maxW, minW + text.contentWidth);
		} else if (!(timeBreak = lastW + timeWidth >= (photo ? maxW : cw)) && lastW + timeWidth >= maxW) {
			maxW = Math.max(maxW, lastW + timeWidth);
		}

		// reacts
		if (reactsText != null) {
			int reactWidth = MP.smallPlainFont.stringWidth(reactsText);
			h += MP.smallPlainFontHeight;
			if (minW + timeWidth + reactWidth >= cw) {
				timeBreak = true;
			} else {
				maxW = Math.max(maxW, minW + timeWidth + reactWidth);
				timeBreak = false;
			}
		}

		// time
		if (timeBreak) {
			h += MP.smallPlainFontHeight;
			maxW = Math.max(maxW, minW + timeWidth);
		}
		this.timeBreak = timeBreak;

		// comment
		if (commentsText != null) {
			maxW = Math.max(maxW, minW + MP.smallBoldFont.stringWidth(commentsText));
			touchZones[order ++] = x;
			touchZones[order ++] = h + y;
			touchZones[order ++] = x + cw;
			touchZones[order ++] = (h += PADDING_HEIGHT * 2 + 1 + MP.smallBoldFontHeight) + y;
			touchZones[order ++] = FOCUS_COMMENT;
		}
		if (space && !((ChatCanvas) container).reverse) h += SPACE_HEIGHT;

		// buttons
		if (replyMarkup != null) {
			Font f = MP.smallBoldFont;

			int by = -BUTTON_GRID_VGAP;
			int bh = replyMarkupButtonHeight = MP.getFontHeight(f) + BUTTON_GRID_VGAP * 2 + BUTTON_PADDING_HEIGHT * 2;
			int count = 0;
			Vector v = new Vector();
			for (int i = 0; i < replyMarkup.length; ++i) {
				String[][] row = replyMarkup[i];

				int rowWidth = 0;
				int cols = 0;
				for (int j = 0; j < row.length; ++j) {
					String s = row[j][0];
					int sw = f.stringWidth(s);
					count++;
					boolean full = false;
					if (rowWidth + sw > cw - (BUTTON_GRID_HGAP + BUTTON_PADDING_WIDTH) * 2) {
						if (cols != 0) {
							cols = 0;
							by += bh;
							rowWidth = 0;
						}
						full = true;
					}

					v.addElement(new Object[] { s, new int[] { rowWidth, by + BUTTON_GRID_VGAP, full ? -1 : 0, cols++ }, row[j] });

					if (full) {
						cols = 0;
						rowWidth = 0;
						by += bh;
					} else {
						rowWidth += sw + (BUTTON_GRID_HGAP + BUTTON_PADDING_WIDTH) * 2;
						maxW = Math.min(cw + PADDING_WIDTH * 2, Math.max(maxW, rowWidth + minW + PADDING_WIDTH * 2));
					}
				}
				if (cols != 0) {
					by += bh;
				}
			}
			{
				bh -= BUTTON_GRID_VGAP * 2;
				int w = maxW - (MARGIN_WIDTH * 2 + MARGIN_SIDE);
				for (int i = v.size() - 1; i >= 0; --i) {
					Object[] btn = (Object[]) v.elementAt(i);
					int[] pos = (int[]) btn[1];
					if (pos[2] == -1 || pos[3] == 0) {
						btn[0] = UILabel.ellipsis((String) btn[0], f, w);
						pos[2] = w;
						pos[3] = bh;
					} else {
						int cols = pos[3];
						int bw = w / (cols + 1);

						btn[0] = UILabel.ellipsis((String) btn[0], f, bw - BUTTON_PADDING_WIDTH * 2);
						pos = (int[]) btn[1];
						pos[0] = cols * bw + BUTTON_GRID_HGAP;
						pos[2] = bw + w - bw * (cols + 1) - BUTTON_GRID_HGAP;
						pos[3] = bh;

						while (cols-- > 0) {
							btn = (Object[]) v.elementAt(--i);
							btn[0] = UILabel.ellipsis((String) btn[0], f, bw - BUTTON_PADDING_WIDTH * 2);
							pos = (int[]) btn[1];
							pos[0] = cols * bw;
							pos[2] = bw - BUTTON_GRID_HGAP;
							if (cols != 0) {
								pos[0] += BUTTON_GRID_HGAP;
								pos[2] -= BUTTON_GRID_HGAP;
							}
							pos[3] = bh;
						}
					}
				}
			}
			by += 2;
			replyMarkupHeight = by;
			replyMarkupRender = new Object[count][];
			for (int i = 0; i < count; ++i) {
				replyMarkupRender[i] = (Object[]) v.elementAt(i);
			}

			touchZones[order ++] = MARGIN_WIDTH;
			touchZones[order ++] = replyMarkupPos = h + y + PADDING_HEIGHT;
			touchZones[order ++] = maxW + PADDING_WIDTH * 2;
			touchZones[order ++] = (h += by) + y + PADDING_HEIGHT;
			touchZones[order ++] = FOCUS_REPLY_MARKUP;
		}

		touchZones[order] = Integer.MIN_VALUE;
		contentWidth = maxW = Math.min(maxW, Math.min(MAX_WIDTH, width));

		if (poll) {
			boolean results = pollVoted || pollClosed;
			int lw = maxW - 10 - minW - pollX;
			int m = 0;
			int n = pollOptionsNum;
			if (results) {
				for (int i = 0; i < n; ++i) {
					if (!pollCalculated) {
						String s = Integer.toString(pollVoters == 0 ? 0 : ((pollOptionsNumbers[i * 3] * 100) / pollVoters)).concat("%");
						pollOptionsTextRender[(i << 1) | 1] = s;
					}
					if (pollOptionsNumbers[i * 3] > m) m = pollOptionsNumbers[i * 3];
				}
				pollCalculated = true;
			}
			for (int i = 0; i < n; ++i) {
				pollOptionsTextRender[i << 1] = UILabel.ellipsis(pollOptionsText[i << 1], MP.smallPlainFont, lw);
				if (results) pollOptionsNumbers[i * 3 + 2] = Math.max(4, pollVoters == 0 ? 0 : (pollOptionsNumbers[i * 3] * lw) / m);
			}
			pollResults = MP.localizePlural(pollVoters, L_vote);
		}

		if (replyText != null) {
			replyTextRender = UILabel.ellipsis(replyText, MP.smallPlainFont, maxW - minW - rw);
		}

		return contentHeight = h + PADDING_HEIGHT;
	}

	boolean grabFocus(int dir) {
		focusDir = dir;
		focus = true;
		if (((ChatCanvas) container).selected != 0) {
			subFocusCurrent = -1;
			return true;
		}
		if (dir != 0 && subFocusLength != 0) {
			if (subFocusLength != 1 || subFocus[0] != FOCUS_SENDER || !hideName) {
				if (subFocusCurrent == -1) {
					subFocusCurrent = dir == -1 ? subFocusLength - 1
							: subFocusLength > 1 && subFocus[0] == FOCUS_SENDER && hideName ? 1 : 0;
				}
				subFocus(subFocusCurrent, dir == -1 ? Canvas.UP : Canvas.DOWN);
			}
		} else {
			subFocusCurrent = -1;
		}
		if (focusChild != null) {
			if (!focusChild.grabFocus(dir)) focusChild = null;
		}
		return true;
	}

	private void subFocus(int idx, int dir) {
		switch (subFocus[idx]) {
		case FOCUS_TEXT:
			if (text != null) {
				focusChild = text;
			}
			break;
		case FOCUS_REPLY_MARKUP:
			if (focusedButton == null && dir != 0 && replyMarkup != null) {
				if (dir == Canvas.UP) {
					Object[][] r = replyMarkup[focusedButtonRow = replyMarkup.length - 1];
					focusedButton = r[focusedButtonCol = r.length - 1];
				} else {
					focusedButton = replyMarkup[focusedButtonRow = 0][focusedButtonCol = 0];
				}
			}
			break;
		case FOCUS_MEDIA:
			if (!poll) break;
			if (pollClosed || pollVoted) {
				focusedPollOption = -1;
				break;
			}
			if (dir == Canvas.UP) {
				focusedPollOption = pollMulti ? pollOptionsNum : pollOptionsNum - 1;
			} else {
				focusedPollOption = 0;
			}
			break;
		}
	}

	void lostFocus() {
		focus = false;
		focusedButton = null;
		if (focusChild != null) {
			focusChild.lostFocus();
			focusChild = null;
		}
	}

	int traverse(int dir) {
		if (((ChatCanvas) container).selected != 0) {
			return Integer.MIN_VALUE;
		}
		if (focusChild != null) {
			int t = focusChild.traverse(dir);
			if (t != Integer.MIN_VALUE) {
				return t;
			}
			if (subFocusLength != 1 && ((dir == Canvas.DOWN && subFocusCurrent + 1 != subFocusLength)
					|| (dir == Canvas.UP && subFocusCurrent != 0))) {
				focusChild.lostFocus();
				focusChild = null;
			}
		}

		if (subFocusLength != 0) {
			if (subFocusLength != 1 || subFocus[0] != FOCUS_SENDER || !hideName) {
				if (subFocusLength > 1 && subFocusCurrent == 0 && subFocus[0] == FOCUS_SENDER && hideName) {
					subFocusCurrent = 1;
				} else if (subFocusCurrent == -1) {
					subFocusCurrent = 0;
				}

				ChatCanvas chat = (ChatCanvas) container;
				int t = (chat.reverse ? chat.height - chat.bottom + chat.scroll - (this.y + contentHeight)
						: chat.top - chat.scroll + this.y);

				if (subFocus[subFocusCurrent] == FOCUS_REPLY_MARKUP && replyMarkup != null) {
					if (replyMarkupRender != null) {
						// TODO vertical navigation
						switch (dir) {
						case Canvas.UP:
						case Canvas.LEFT:
							if (t + replyMarkupPos + getReplyMarkupY(focusedButton) <= chat.top) {
								return 0;
							}
							if (focusedButtonRow != 0 || focusedButtonCol != 0) {
//								if (dir == Canvas.UP && focusedButtonRow != 0) { // this won't do, have to count laid out position
//									if (focusedButtonCol >= replyMarkup[--focusedButtonRow].length) {
//										focusedButtonCol = replyMarkup[focusedButtonRow].length - 1;
//									}
//								} else
								if (focusedButtonCol-- == 0) {
									focusedButtonCol = replyMarkup[--focusedButtonRow].length - 1;
								}
								focusedButton = replyMarkup[focusedButtonRow][focusedButtonCol];

								if (t + replyMarkupPos + getReplyMarkupY(focusedButton) <= chat.top) {
									return 0;
								}
								return Integer.MAX_VALUE;
							}
							break;
						case Canvas.DOWN:
						case Canvas.RIGHT:
							if (t + replyMarkupPos + replyMarkupButtonHeight + getReplyMarkupY(focusedButton) >= chat.height - chat.bottom) {
								return 0;
							}
							if (focusedButtonRow != replyMarkup.length - 1 || focusedButtonCol != replyMarkup[replyMarkup.length - 1].length - 1) {
//								if (dir == Canvas.DOWN && focusedButtonRow != replyMarkup.length - 1) {
//									if (focusedButtonCol >= replyMarkup[++focusedButtonRow].length) {
//										focusedButtonCol = replyMarkup[focusedButtonRow].length - 1;
//									}
//								} else
								if (++focusedButtonCol == replyMarkup[focusedButtonRow].length) {
									++focusedButtonRow;
									focusedButtonCol = 0;
								}
								focusedButton = replyMarkup[focusedButtonRow][focusedButtonCol];

								if (t + replyMarkupPos + replyMarkupButtonHeight + getReplyMarkupY(focusedButton) >= chat.height - chat.bottom) {
									return 0;
								}
								return Integer.MAX_VALUE;
							}
							break;
						}
					}
				}

				if (subFocus[subFocusCurrent] == FOCUS_MEDIA && poll && !pollClosed && !pollVoted) {
					if (focusedPollOption == -1) {
						focusedPollOption = 0;
					} else {
						switch (dir) {
						case Canvas.UP:
							if (focusedPollOption != 0) {
								if (t + pollY + focusedPollOption * (28 + MP.smallPlainFontHeight) <= chat.top) {
									return 0;
								}
								--focusedPollOption;
								if (t + pollY + focusedPollOption * (28 + MP.smallPlainFontHeight) <= chat.top) {
									return 0;
								}
								return Integer.MAX_VALUE;
							}
							break;
						case Canvas.DOWN:
							if (pollMulti ? (focusedPollOption < pollOptionsNum) : (focusedPollOption < pollOptionsNum - 1)) {
								if (t + pollY + (focusedPollOption + 1) * (28 + MP.smallPlainFontHeight) >= chat.height - chat.bottom) {
									return 0;
								}
								++focusedPollOption;
								if (t + pollY + (focusedPollOption + 1) * (28 + MP.smallPlainFontHeight) >= chat.height - chat.bottom) {
									return 0;
								}
								return Integer.MAX_VALUE;
							}
							break;
						}
					}
				}

				{ // focus zone outside screen check
					int touchZone = -1;
					for (int i = 0; i < touchZones.length && touchZones[i] != Integer.MIN_VALUE; i += 5) {
						if (touchZones[i + 4] == subFocus[subFocusCurrent]) {
							touchZone = i;
							break;
						}
					}

					if (touchZone != -1) {
						if (t + touchZones[touchZone + 3] <= chat.top) {
							if (dir == Canvas.UP) return 0;
						} else if (t + touchZones[touchZone + 1] >= chat.height - chat.bottom) {
							if (dir == Canvas.DOWN) return 0;
						}
					}
				}

				if (dir == Canvas.UP) {
					if (subFocusCurrent == 0)
						return Integer.MIN_VALUE;
					if (subFocusCurrent == 1 && subFocus[0] == FOCUS_SENDER && hideName)
						return Integer.MIN_VALUE;
					subFocus(--subFocusCurrent, dir);
					if (focusChild != null) {
						if (!focusChild.grabFocus(-1)) focusChild = null;
					}
					return Integer.MAX_VALUE;
				} else if (dir == Canvas.DOWN) {
					if (subFocusCurrent == subFocusLength - 1)
						return Integer.MIN_VALUE;
					subFocus(++subFocusCurrent, dir);
					if (focusChild != null) {
						if (!focusChild.grabFocus(1)) focusChild = null;
					}
					return Integer.MAX_VALUE;
				}
			}
		}
		if (dir == Canvas.LEFT && ((ChatCanvas) container).canWrite) {
			menuAction(LReply, true);
			return Integer.MAX_VALUE;
		}
		return Integer.MIN_VALUE;
	}

	private int getReplyMarkupY(Object btn) {
		for (int i = 0; i < replyMarkupRender.length; i++) {
			Object[] r = replyMarkupRender[i];
			if (r[2] == btn) return ((int[]) r[1])[1];
		}
		return -1;
	}

//	private int getFocusY(int focus) {
//		for (int i = 0; i < touchZones.length; i += 5) {
//			if (touchZones[i + 4] == focus) {
//				return touchZones[i + 1];
//			}
//		}
//		return -1;
//	}

	boolean action() {
		if (selected) {
			selected = false;
			((ChatCanvas) container).unselected(this);
			return true;
		}
		if (((ChatCanvas) container).selected != 0) {
			selected = true;
			((ChatCanvas) container).selected(this);
			return true;
		}
		if (focusChild != null && focusChild.action()) {
			return true;
		}
		if (subFocusCurrent != -1) {
			return action(subFocus[subFocusCurrent]);
		}
		return false;
	}

	private boolean action(int focus) {
		switch (focus) {
		case FOCUS_SENDER:
			profileAction();
			return true;
		case FOCUS_FORWARD:
			if (fwdPeer != null) {
				MP.openChat(fwdPeer, fwdMsgId);
			} else if (fwdFromId != null) {
				MP.openProfile(fwdFromId, null, 0);
			}
			return true;
		case FOCUS_REPLY:
			if (replyPeer == null || replyPeer.equals(peerId)) {
				((ChatCanvas) container).openMessage(Integer.toString(replyMsgId), -1);
				return true;
			}
			MP.openChat(replyPeer, replyMsgId);
			return true;
		case FOCUS_MEDIA:
			if (mediaPlayable || voice) {
				menuAction(LPlay_Item, true);
			} else if (photo) {
				menuAction(LViewImage, true);
			} else if (mediaDownload) {
				menuAction(LDownload, true);
			} else if (mediaUrl != null) {
				MP.openUrl(mediaUrl, true);
			} else if (poll) {
				if (focusedPollOption != -1 && !pollVoted && !pollClosed) {
					if (pollMulti) {
						if (focusedPollOption == pollOptionsNum) {
							// submit multiple choice vote
							synchronized (this) {
								if (MP.sending) return true;
								MP.sending = true;
							}

							Vector v = new Vector(pollOptionsNum);
							for (int i = 0; i < pollOptionsNum; ++i) {
								if (pollSelected[i]) v.addElement(pollOptionsText[(i << 1) | 1]);
							}
							MP.midlet.start(MP.RUN_SEND_VOTE, new Object[] { this.peerId, Integer.toString(this.id), v });
							return true;
						}
						pollSelected[focusedPollOption] = !pollSelected[focusedPollOption];
						return true;
					}
					synchronized (this) {
						if (MP.sending) return true;
						MP.sending = true;
					}

					MP.midlet.start(MP.RUN_SEND_VOTE, new Object[] { this.peerId, Integer.toString(this.id),
							pollOptionsText[(focusedPollOption << 1) | 1] });
					return true;
				}
			}
			return true;
		case FOCUS_COMMENT:
			commentAction();
			return true;
		case FOCUS_REPLY_MARKUP:
			if (focusedButton == null) return false;

			if (((String[]) focusedButton).length == 3) {
				synchronized (this) {
					if (MP.sending) return true;
					MP.sending = true;
				}

				MP.midlet.start(MP.RUN_BOT_CALLBACK, new String[] { this.peerId, Integer.toString(this.id), ((String[]) focusedButton)[2]});
			} else if (((String[]) focusedButton)[1] == null) {
				synchronized (this) {
					if (MP.sending) return true;
					MP.sending = true;
				}

				MP.midlet.start(MP.RUN_SEND_MESSAGE, new Object[] {
						((String[]) focusedButton)[0], peerId, null, null, null, null, null, null, null, null
				});
			} else {
				MP.openUrl(((String[]) focusedButton)[1], true);
			}
			return true;
		}
		return false;
	}

	void menuAction(int option, boolean selected) {
		String idStr = Integer.toString(this.id);
		switch (option) {
		case LReply:
//			MP.display(MP.writeForm(peerId, idStr, "", null, null, null));
			((ChatCanvas) container).startReply(this);
			break;
		case LEdit:
			((ChatCanvas) container).startEdit(this);
			break;
		case LPin: {
			MP.confirm(MP.RUN_PIN_MESSAGE | 0x100 | 0x200,
					new String[] { peerId, idStr },
					null,
					MP.L[LPinMessage_Alert]);
			break;
		}
		case LCopyMessage:
//			if (text != null) {
//				StringBuffer sb = new StringBuffer();
//				int l = text.parsed.size();
//				for (int i = 0; i < l; i++) {
//					sb.append((String) ((Object[]) text.parsed.elementAt(i))[0]);
//				}
//				MP.copy("", sb.toString());
//			}
			MP.copy("", origText);
			break;
		case LCopyMessageLink:
			MP.copyMessageLink(peerId, idStr);
			break;
		case LForward:
			MP.openLoad(new ChatsCanvas(peerId, idStr));
			break;
		case LDelete: {
			MP.confirm(MP.RUN_DELETE_MESSAGE | 0x100 | 0x200,
					new String[] { peerId, idStr },
					null,
					MP.L[LDeleteMessage_Alert]);
			break;
		}
		case LViewImage:
			if (MP.useView) {
				MP.display(new ViewCanvas(peerId, idStr));
				break;
			}
		case LDownload:
			if (voice) {
				MP.midlet.browseUser(VOICE_URL + "?c=" + peerId + "&m=" + id);
				break;
			}
			String name = mediaFileName;
			if (name == null && photo) {
				name = peerId + '_' + id + ".jpg";
			}
			MP.midlet.downloadDocument(peerId, idStr, name, Long.toString(fileSize));
			break;
		case LPlay_Item:
			if (voice) {
				MP.startVoiceMessage(peerId, id, audioDuration, MP.getName(fromId, true));
				break;
			}
			MP.display(MP.loadingAlert(MP.L[LLoading]), MP.current);
			MP.midlet.start(MP.RUN_LOAD_PLAYLIST, new String[] {peerId, audio ? "3" : "6", idStr});
			break;
		case LGoTo:
			MPChat parent = ((ChatCanvas) container).parent;
			if (parent != null) {
				MP.goBackTo((Displayable) parent);
				parent.resetChat();
				parent.openMessage(idStr, -1);
			} else {
				((ChatCanvas) container).resetChat();
				((ChatCanvas) container).openMessage(idStr, -1);
			}
			break;
		case LSelect:
			if (selected) break;
			selected = true;
			((ChatCanvas) container).selected(this);
			break;
		case LSeenList:
			MP.openLoad(new ChatsList(MP.L[LSeenList_Title],
					"getMessageReadParticipants&peer=" + ((ChatCanvas) container).id + "&id=" + idStr,
					null, false));
			break;
		case LRetractVote:
			synchronized (this) {
				if (MP.sending) break;
				MP.sending = true;
			}

			MP.midlet.start(MP.RUN_SEND_VOTE, new Object[] { this.peerId, Integer.toString(this.id), null });
			break;
		}
	}

	private int[] subMenu(int focus) {
		if (focus == FOCUS_MEDIA) {
			if (voice && MP.voiceConversion) {
				return new int[] { LPlay_Item, LDownload };
			} else if (mediaPlayable) {
				return new int[] { LPlay_Item, LDownload };
			} else if (photo) {
				return new int[] { LViewImage, LDownload };
			} else if (mediaDownload) {
				return new int[] { LDownload };
//			} else if (poll && pollVoted && !pollClosed) {
//				return new int[] { LRetractVote };
			}
		}
		return null;
	}

	int[] menu() {
		if (selected) {
			return null;
		}
		if (((ChatCanvas) container).selected != 0) {
			return null;
		}
		int[] item = focusChild != null ? focusChild.menu() : null;

		if (item == null && subFocusCurrent != -1 && subFocusLength != 0) {
			item = subMenu(subFocus[subFocusCurrent]);
		}

		int[] general = new int[10];
		int count = 0;
		ChatCanvas chat = (ChatCanvas) container;
		if (chat.query != null || chat.mediaFilter != null) {
			general[count++] = LGoTo;
			general[count++] = LForward;
		} else if (action) {
			if (chat.canWrite) general[count++] = LReply;
			if (chat.channel) general[count++] = LCopyMessageLink;
			if (chat.canDelete) general[count++] = LDelete;
		} else {
			if (chat.canWrite) general[count++] = LReply;
			if (out && !fwd && !poll) general[count++] = LEdit;
			if (chat.canPin) general[count++] = LPin;
			if (poll && !pollClosed && pollVoted) general[count++] = LRetractVote;
			if (origText != null && origText.length() != 0) general[count++] = LCopyMessage;
			if (!chat.selfChat && !chat.user) general[count++] = LCopyMessageLink;
			general[count++] = LForward;
			if (chat.canDelete || out) general[count++] = LDelete;
			if (out && chat.canSeeRead && read && !poll) general[count++] = LSeenList;
		}
		general[count++] = LSelect;
		general[count] = Integer.MIN_VALUE;
		if (item == null) {
			return general;
		}

		int[] menu = new int[item.length + general.length];
		System.arraycopy(item, 0, menu, 0, item.length);
		System.arraycopy(general, 0, menu, item.length, general.length);
		return menu;
	}

	boolean tap(int x, int y, boolean longTap) {
		subFocusCurrent = -1;
		if (selected) {
			selected = false;
			((ChatCanvas) container).unselected(this);
			return false;
		}
		if (((ChatCanvas) container).selected != 0) {
			selected = true;
			((ChatCanvas) container).selected(this);
			return false;
		}
		int w = ((ChatCanvas) container).width;
		int cw = contentWidth;
		if (out && w < 900) {
			x -= w - cw;
		}
		x -= (out && w < 900 ? MARGIN_SIDE : 0);
		if (text != null && text.focusable && y > text.y && y < text.y + text.contentHeight) {
			focusChild = text;
			if (text.tap(x - PADDING_WIDTH - MARGIN_WIDTH, y - text.y, longTap))
				return true;
		}
		if (x > 0 && x < contentWidth) {
			for (int i = 0; i < touchZones.length && touchZones[i] != Integer.MIN_VALUE; i += 5) {
				if (x >= touchZones[i] && y >= touchZones[i + 1] && x <= touchZones[i + 2] && y <= touchZones[i + 3]) {
					int focus = touchZones[i + 4];
					for (int j = 0; j < subFocusLength; j++) {
						if (subFocus[j] == focus) {
							subFocus(subFocusCurrent = j, 0);
							break;
						}
					}
					if (focus == FOCUS_REPLY_MARKUP) {
						focusedButton = null;
						x -= touchZones[i];
						y -= touchZones[i + 1];
						for (int j = 0; j < replyMarkupRender.length; ++j) {
							int[] pos = (int[]) replyMarkupRender[j][1];
							if (x >= pos[0] && y >= pos[1] && x <= pos[0] + pos[2] && y <= pos[1] + pos[3]) {
								focusedButton = replyMarkupRender[j][2];
								break;
							}
						}
					}
					if (focus == FOCUS_MEDIA && poll) {
						y -= pollY;
						int ih = 28 + MP.smallPlainFontHeight;
						if (y >= 0 && y <= (pollOptionsNum + 1) * ih) {
							focusedPollOption = y / ih;
						} else {
							focusedPollOption = -1;
						}
					}
					int[] menu;
					if (longTap && (menu = subMenu(focus)) != null) {
						((ChatCanvas) container).showMenu(this, menu);
						return true;
					}
					if (!longTap && action(focus)) {
						return true;
					}
					break;
				}
			}
		}
		if (!longTap && (((ChatCanvas) container).query != null || ((ChatCanvas) container).mediaFilter != null)) {
			menuAction(LGoTo, true);
			return true;
		}
		if (longTap) {
			selected = true;
			((ChatCanvas) container).selected(this);
			return true;
		}
		((ChatCanvas) container).showMenu(this, menu());
		return true;
	}

	private void profileAction() {
		if (fromId != null) MP.openProfile(fromId, null, 0);
	}

	private void commentAction() {
		MP.openLoad(new ChatCanvas(commentPeer, peerId, Integer.toString(id), commentRead));
	}

	public void edit(JSONObject msg, ChatCanvas chat) {
//		edited = true;
		init(msg, chat);
	}

	public void updatePoll(JSONObject update) {
		parsePoll(update.getObject("poll"));
	}

	void select() {
		if (selected) return;
		selected = true;
		((ChatCanvas) container).selected(this);
	}

	void unselect() {
		if (!selected) return;
		selected = false;
		((ChatCanvas) container).unselected(this);
	}

	private void loadImage() {
		if (imageQueued) return;
		imageQueued = true;
		MP.queueImage(this, this);
	}

}
//#endif
