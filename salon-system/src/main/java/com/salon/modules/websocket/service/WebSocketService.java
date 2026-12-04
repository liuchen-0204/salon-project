package com.salon.modules.websocket.service;

import com.salon.modules.websocket.handler.SalonWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * WebSocket 消息推送服务
 */
@Service
public class WebSocketService {

    @Autowired
    private SalonWebSocketHandler webSocketHandler;

    /**
     * 推送消息给指定用户
     *
     * @param userId  接收用户ID
     * @param type    消息类型: NEW_APPOINTMENT / APPOINTMENT_CONFIRMED / APPOINTMENT_COMPLETED / ...
     * @param title   标题
     * @param content 内容
     * @param data    附加数据
     */
    public void pushToUser(Long userId, String type, String title, String content, Object data) {
        Map<String, Object> message = new HashMap<>();
        message.put("type", type);
        message.put("title", title);
        message.put("content", content);
        message.put("data", data);
        message.put("timestamp", LocalDateTime.now().toString());
        webSocketHandler.sendToUser(userId, message);
    }

    /** 新预约提醒 -> 发型师 */
    public void notifyNewAppointment(Long stylistUserId, String customerName, String serviceName, String time) {
        pushToUser(stylistUserId, "NEW_APPOINTMENT",
                "🔔 新预约提醒",
                String.format("顾客「%s」预约了 %s 的「%s」", customerName, time, serviceName),
                null);
    }

    /** 预约确认 -> 顾客 */
    public void notifyAppointmentConfirmed(Long customerId, String stylistName, String time) {
        pushToUser(customerId, "APPOINTMENT_CONFIRMED",
                "✅ 预约已确认",
                String.format("%s 已确认您 %s 的预约，期待您的到来", stylistName, time),
                null);
    }

    /** 服务完成 -> 顾客 */
    public void notifyAppointmentCompleted(Long customerId, String stylistName) {
        pushToUser(customerId, "APPOINTMENT_COMPLETED",
                "💇 服务已完成",
                String.format("%s 已为您完成服务，期待您的评价", stylistName),
                null);
    }

    /** 预约取消 -> 双方 */
    public void notifyAppointmentCancelled(Long userId, String reason) {
        pushToUser(userId, "APPOINTMENT_CANCELLED",
                "❌ 预约已取消",
                "取消原因：" + reason,
                null);
    }

    /** 服务开始前提醒 -> 顾客 */
    public void notifyServiceReminder(Long customerId, String stylistName, String time) {
        pushToUser(customerId, "SERVICE_REMINDER",
                "⏰ 服务即将开始",
                String.format("您预约 %s 的服务还有30分钟开始，请准时到店", time),
                null);
    }

    /** 新评价 -> 发型师 */
    public void notifyNewReview(Long stylistUserId, String customerName, int rating) {
        pushToUser(stylistUserId, "NEW_REVIEW",
                "💬 收到新评价",
                String.format("顾客「%s」给了您 %d 星评价", customerName, rating),
                null);
    }
}
