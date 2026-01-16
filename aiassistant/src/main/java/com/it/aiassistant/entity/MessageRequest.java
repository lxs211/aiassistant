package com.it.aiassistant.entity;

/**
     * 消息请求体
     */
    public  class MessageRequest {
        private String message;
        private String sessionId;

        // getter and setter
        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getSessionId() {
            return sessionId;
        }

        public void setSessionId(String sessionId) {
            this.sessionId = sessionId;
        }
    }