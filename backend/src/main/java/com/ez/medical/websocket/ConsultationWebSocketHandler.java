package com.ez.medical.websocket;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ez.medical.entity.Consultation;
import com.ez.medical.entity.ConsultationMessage;
import com.ez.medical.entity.Doctor;
import com.ez.medical.entity.Patient;
import com.ez.medical.entity.User;
import com.ez.medical.mapper.ConsultationMapper;
import com.ez.medical.mapper.ConsultationMessageMapper;
import com.ez.medical.mapper.DoctorMapper;
import com.ez.medical.mapper.PatientMapper;
import com.ez.medical.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ConsultationWebSocketHandler extends TextWebSocketHandler {

    private static final Logger logger = LoggerFactory.getLogger(ConsultationWebSocketHandler.class);

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final Map<Integer, WebSocketSession> userSessions = new ConcurrentHashMap<>();

    private static final Map<Integer, Object> sessionLocks = new ConcurrentHashMap<>();

    @Autowired
    private ConsultationMapper consultationMapper;

    @Autowired
    private ConsultationMessageMapper consultationMessageMapper;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private PatientMapper patientMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Integer userId = getUserId(session);
        if (userId != null) {
            userSessions.put(userId, session);
            sessionLocks.putIfAbsent(userId, new Object());
            logger.info("WebSocket连接建立: userId={}, 当前在线用户数={}", userId, userSessions.size());
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            JSONObject payload = JSON.parseObject(message.getPayload());
            String type = payload.getString("type");
            logger.debug("收到WebSocket消息: type={}, userId={}", type, getUserId(session));

            switch (type) {
                case "CHAT":
                    handleChatMessage(session, payload);
                    break;
                case "CONSULTATION_REQUEST":
                    handleConsultationRequest(session, payload);
                    break;
                case "CONSULTATION_ACCEPT":
                    handleConsultationAccept(session, payload);
                    break;
                case "CONSULTATION_REJECT":
                    handleConsultationReject(session, payload);
                    break;
                case "CONSULTATION_FINISH":
                    handleConsultationFinish(session, payload);
                    break;
                case "CONSULTATION_CANCEL":
                    handleConsultationCancel(session, payload);
                    break;
                case "PING":
                    sendMessageToUser(getUserId(session), createPongMessage());
                    break;
                default:
                    logger.warn("未知消息类型: {}", type);
            }
        } catch (Exception e) {
            logger.error("处理WebSocket消息异常", e);
            sendError(session, "消息处理失败: " + e.getMessage());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Integer userId = getUserId(session);
        if (userId != null) {
            userSessions.remove(userId);
            sessionLocks.remove(userId);
            logger.info("WebSocket连接关闭: userId={}, status={}, 当前在线用户数={}", userId, status, userSessions.size());
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        Integer userId = getUserId(session);
        logger.error("WebSocket传输错误: userId={}", userId, exception);
        if (session.isOpen()) {
            try {
                session.close();
            } catch (IOException e) {
                logger.warn("关闭WebSocket会话失败: userId={}", userId, e);
            }
        }
        if (userId != null) {
            userSessions.remove(userId);
            sessionLocks.remove(userId);
        }
    }

    private void handleChatMessage(WebSocketSession session, JSONObject payload) throws Exception {
        Integer senderId = getUserId(session);
        Integer consultationId = payload.getInteger("consultationId");
        String content = payload.getString("content");

        if (senderId == null || consultationId == null || content == null) {
            sendError(session, "消息参数不完整");
            return;
        }

        Consultation consultation = consultationMapper.findById(consultationId);
        if (consultation == null) {
            sendError(session, "问诊不存在");
            return;
        }
        if (!"1".equals(consultation.getStatus())) {
            sendError(session, "问诊未在进行中，无法发送消息");
            return;
        }

        Integer role = getRole(session);
        ConsultationMessage msg = new ConsultationMessage();
        msg.setConsultationId(consultationId);
        msg.setSenderId(senderId);
        msg.setSenderRole(role);
        msg.setMessageType("text");
        msg.setContent(content);
        msg.setCreateTime(LocalDateTime.now());
        consultationMessageMapper.insert(msg);

        User senderUser = userMapper.findById(senderId);
        String senderName = senderUser != null ? senderUser.getName() : "未知";

        JSONObject chatMsg = new JSONObject();
        chatMsg.put("type", "CHAT");
        chatMsg.put("consultationId", consultationId);
        chatMsg.put("messageId", msg.getId());
        chatMsg.put("senderId", senderId);
        chatMsg.put("senderRole", role);
        chatMsg.put("senderName", senderName);
        chatMsg.put("content", content);
        chatMsg.put("messageType", "text");
        chatMsg.put("createTime", msg.getCreateTime().format(FORMATTER));

        Integer patientUserId = getUserIdFromPatientId(consultation.getPatientId());
        Integer doctorUserId = getUserIdFromDoctorId(consultation.getDoctorId());

        logger.info("转发聊天消息: consultationId={}, senderId={}, patientUserId={}, doctorUserId={}",
                consultationId, senderId, patientUserId, doctorUserId);

        sendMessageToUser(patientUserId, chatMsg);
        sendMessageToUser(doctorUserId, chatMsg);
    }

    private void handleConsultationRequest(WebSocketSession session, JSONObject payload) throws Exception {
        Integer patientUserId = getUserId(session);
        Integer doctorId = payload.getInteger("doctorId");
        String symptoms = payload.getString("symptoms");

        Patient patient = patientMapper.findByUserId(patientUserId);
        if (patient == null) {
            sendError(session, "患者信息不存在");
            return;
        }

        Consultation consultation = new Consultation();
        consultation.setPatientId(patient.getId());
        consultation.setDoctorId(doctorId);
        consultation.setStatus("0");
        consultation.setSymptoms(symptoms);
        consultation.setStartTime(LocalDateTime.now());
        consultation.setCreateTime(LocalDateTime.now());
        consultation.setUpdateTime(LocalDateTime.now());
        consultationMapper.insert(consultation);

        User patientUser = userMapper.findById(patientUserId);
        String patientName = patientUser != null ? patientUser.getName() : "患者";
        Doctor doctor = doctorMapper.findById(doctorId);
        String department = doctor != null ? doctor.getDepartment() : "";
        String title = doctor != null ? doctor.getTitle() : "";

        JSONObject notifyMsg = new JSONObject();
        notifyMsg.put("type", "CONSULTATION_REQUEST");
        notifyMsg.put("consultationId", consultation.getId());
        notifyMsg.put("patientId", patient.getId());
        notifyMsg.put("patientUserId", patientUserId);
        notifyMsg.put("patientName", patientName);
        notifyMsg.put("symptoms", symptoms);
        notifyMsg.put("department", department);
        notifyMsg.put("title", title);
        notifyMsg.put("createTime", consultation.getCreateTime().format(FORMATTER));

        Integer doctorUserId = getUserIdFromDoctorId(doctorId);
        logger.info("问诊请求: patientUserId={}, doctorUserId={}, consultationId={}",
                patientUserId, doctorUserId, consultation.getId());
        sendMessageToUser(doctorUserId, notifyMsg);

        JSONObject confirmMsg = new JSONObject();
        confirmMsg.put("type", "CONSULTATION_CREATED");
        confirmMsg.put("consultationId", consultation.getId());
        confirmMsg.put("doctorId", doctorId);
        confirmMsg.put("symptoms", symptoms);
        confirmMsg.put("status", "0");
        confirmMsg.put("createTime", consultation.getCreateTime().format(FORMATTER));
        sendMessageToUser(patientUserId, confirmMsg);
    }

    private void handleConsultationAccept(WebSocketSession session, JSONObject payload) throws Exception {
        Integer doctorUserId = getUserId(session);
        Integer consultationId = payload.getInteger("consultationId");

        Consultation consultation = consultationMapper.findById(consultationId);
        if (consultation == null) {
            sendError(session, "问诊不存在");
            return;
        }
        if (!"0".equals(consultation.getStatus())) {
            sendError(session, "问诊状态异常，无法接诊");
            return;
        }

        consultation.setStatus("1");
        consultation.setUpdateTime(LocalDateTime.now());
        consultationMapper.update(consultation);

        User doctorUser = userMapper.findById(doctorUserId);
        String doctorName = doctorUser != null ? doctorUser.getName() : "医生";

        JSONObject notifyMsg = new JSONObject();
        notifyMsg.put("type", "CONSULTATION_ACCEPTED");
        notifyMsg.put("consultationId", consultationId);
        notifyMsg.put("doctorName", doctorName);
        notifyMsg.put("status", "1");

        Integer patientUserId = getUserIdFromPatientId(consultation.getPatientId());
        logger.info("接诊: consultationId={}, doctorUserId={}, patientUserId={}",
                consultationId, doctorUserId, patientUserId);
        sendMessageToUser(patientUserId, notifyMsg);
        sendMessageToUser(doctorUserId, notifyMsg);
    }

    private void handleConsultationReject(WebSocketSession session, JSONObject payload) throws Exception {
        Integer doctorUserId = getUserId(session);
        Integer consultationId = payload.getInteger("consultationId");

        Consultation consultation = consultationMapper.findById(consultationId);
        if (consultation == null) {
            sendError(session, "问诊不存在");
            return;
        }

        consultation.setStatus("3");
        consultation.setUpdateTime(LocalDateTime.now());
        consultationMapper.update(consultation);

        JSONObject notifyMsg = new JSONObject();
        notifyMsg.put("type", "CONSULTATION_REJECTED");
        notifyMsg.put("consultationId", consultationId);
        notifyMsg.put("status", "3");

        Integer patientUserId = getUserIdFromPatientId(consultation.getPatientId());
        sendMessageToUser(patientUserId, notifyMsg);
        sendMessageToUser(doctorUserId, notifyMsg);
    }

    private void handleConsultationFinish(WebSocketSession session, JSONObject payload) throws Exception {
        Integer senderUserId = getUserId(session);
        Integer consultationId = payload.getInteger("consultationId");
        String diagnosis = payload.getString("diagnosis");
        String prescription = payload.getString("prescription");

        Consultation consultation = consultationMapper.findById(consultationId);
        if (consultation == null) {
            sendError(session, "问诊不存在");
            return;
        }
        if (!"1".equals(consultation.getStatus())) {
            sendError(session, "问诊未在进行中，无法结束");
            return;
        }

        consultation.setStatus("2");
        consultation.setDiagnosis(diagnosis);
        consultation.setPrescription(prescription);
        consultation.setEndTime(LocalDateTime.now());
        consultation.setUpdateTime(LocalDateTime.now());
        consultationMapper.update(consultation);

        Integer role = getRole(session);
        String finishBy = role == 2 ? "医生" : "患者";

        JSONObject notifyMsg = new JSONObject();
        notifyMsg.put("type", "CONSULTATION_FINISHED");
        notifyMsg.put("consultationId", consultationId);
        notifyMsg.put("status", "2");
        notifyMsg.put("finishBy", finishBy);
        notifyMsg.put("diagnosis", diagnosis);
        notifyMsg.put("prescription", prescription);

        Integer patientUserId = getUserIdFromPatientId(consultation.getPatientId());
        Integer doctorUserId = getUserIdFromDoctorId(consultation.getDoctorId());
        sendMessageToUser(patientUserId, notifyMsg);
        sendMessageToUser(doctorUserId, notifyMsg);
    }

    private void handleConsultationCancel(WebSocketSession session, JSONObject payload) throws Exception {
        Integer patientUserId = getUserId(session);
        Integer consultationId = payload.getInteger("consultationId");

        Consultation consultation = consultationMapper.findById(consultationId);
        if (consultation == null) {
            sendError(session, "问诊不存在");
            return;
        }
        if (!"0".equals(consultation.getStatus())) {
            sendError(session, "只能取消待接诊的问诊");
            return;
        }

        consultation.setStatus("3");
        consultation.setUpdateTime(LocalDateTime.now());
        consultationMapper.update(consultation);

        JSONObject notifyMsg = new JSONObject();
        notifyMsg.put("type", "CONSULTATION_CANCELLED");
        notifyMsg.put("consultationId", consultationId);
        notifyMsg.put("status", "3");

        Integer doctorUserId = getUserIdFromDoctorId(consultation.getDoctorId());
        sendMessageToUser(doctorUserId, notifyMsg);
        sendMessageToUser(patientUserId, notifyMsg);
    }

    public void sendNotificationToUser(Integer userId, JSONObject message) {
        sendMessageToUser(userId, message);
    }

    private void sendMessageToUser(Integer userId, JSONObject message) {
        if (userId == null) {
            logger.warn("发送消息失败: userId为null");
            return;
        }
        WebSocketSession session = userSessions.get(userId);
        if (session == null) {
            logger.warn("发送消息失败: userId={} 不在线, 当前在线用户: {}", userId, userSessions.keySet());
            return;
        }
        if (!session.isOpen()) {
            logger.warn("发送消息失败: userId={} 的会话已关闭", userId);
            userSessions.remove(userId);
            sessionLocks.remove(userId);
            return;
        }

        Object lock = sessionLocks.computeIfAbsent(userId, k -> new Object());
        synchronized (lock) {
            try {
                if (session.isOpen()) {
                    session.sendMessage(new TextMessage(message.toJSONString()));
                    logger.debug("消息发送成功: userId={}, type={}", userId, message.getString("type"));
                }
            } catch (IllegalStateException e) {
                logger.error("发送WebSocket消息失败(会话状态异常): userId={}", userId, e);
                userSessions.remove(userId);
                sessionLocks.remove(userId);
            } catch (IOException e) {
                logger.error("发送WebSocket消息失败(IO异常): userId={}", userId, e);
            } catch (Exception e) {
                logger.error("发送WebSocket消息失败(未知异常): userId={}", userId, e);
            }
        }
    }

    private JSONObject createPongMessage() {
        JSONObject pong = new JSONObject();
        pong.put("type", "PONG");
        return pong;
    }

    private void sendError(WebSocketSession session, String errorMsg) {
        try {
            JSONObject error = new JSONObject();
            error.put("type", "ERROR");
            error.put("message", errorMsg);
            if (session.isOpen()) {
                Integer userId = getUserId(session);
                Object lock = userId != null ? sessionLocks.computeIfAbsent(userId, k -> new Object()) : new Object();
                synchronized (lock) {
                    if (session.isOpen()) {
                        session.sendMessage(new TextMessage(error.toJSONString()));
                    }
                }
            }
        } catch (Exception e) {
            logger.error("发送错误消息失败", e);
        }
    }

    private Integer getUserId(WebSocketSession session) {
        Map<String, Object> attributes = session.getAttributes();
        if (attributes != null) {
            Object userId = attributes.get("userId");
            if (userId instanceof Integer) {
                return (Integer) userId;
            }
        }
        return null;
    }

    private Integer getRole(WebSocketSession session) {
        Map<String, Object> attributes = session.getAttributes();
        if (attributes != null) {
            Object role = attributes.get("role");
            if (role instanceof Integer) {
                return (Integer) role;
            }
        }
        return null;
    }

    private Integer getUserIdFromPatientId(Integer patientId) {
        if (patientId == null) return null;
        Patient patient = patientMapper.findById(patientId);
        return patient != null ? patient.getUserId() : null;
    }

    private Integer getUserIdFromDoctorId(Integer doctorId) {
        if (doctorId == null) return null;
        Doctor doctor = doctorMapper.findById(doctorId);
        return doctor != null ? doctor.getUserId() : null;
    }
}
