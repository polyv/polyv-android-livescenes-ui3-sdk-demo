package com.easefun.polyv.livewatch.modules.player.danmu;

/**
 * 弹幕控制接口
 */
public interface IPLVLWDanmuController {

    /**
     * 显示
     */
    void show();

    /**
     * 隐藏
     */
    void hide();

    /**
     * 发送弹幕
     *
     * @param message 弹幕信息
     */
    void sendDanmaku(CharSequence message);

    /**
     * 清空弹幕
     */
    void clear();

    /**
     * 释放
     */
    void release();

    /**
     * 设置弹幕速度
     *
     * @param speed 弹幕速度
     */
    void setDanmuSpeed(int speed);
}
