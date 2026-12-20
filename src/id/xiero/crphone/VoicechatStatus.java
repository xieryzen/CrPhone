package id.xiero.crphone;

/** State shared with the optional Simple Voice Chat bridge without linking the core client to its API. */
final class VoicechatStatus {
 static volatile boolean connected;
 private VoicechatStatus(){}
}
