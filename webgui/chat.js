// 聊天模块封装（仅AI回复支持Markdown）
const ChatModule = (function() {
    // DOM元素缓存
    const elements = {
        chatMessages: document.getElementById('chatMessages'),
        messageInput: document.getElementById('messageInput'),
        sendButton: document.getElementById('sendButton'),
        errorMessage: document.getElementById('errorMessage')
    };
    
    // 配置
    const config = {
        apiBaseUrl: 'http://localhost:9001/ai/chat/flux',
        userId: 'user_' + Math.random().toString(36).substr(2, 9)
    };
    
    // 初始化
    function init() {
        setupEventListeners();
        adjustTextareaHeight();
        loadChatHistory();
    }
    
    // 设置事件监听器
    function setupEventListeners() {
        elements.sendButton.addEventListener('click', sendMessage);
        elements.messageInput.addEventListener('keydown', handleKeyDown);
        elements.messageInput.addEventListener('input', adjustTextareaHeight);
    }
    
    // 处理键盘事件（Enter发送，Shift+Enter换行）
    function handleKeyDown(e) {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            sendMessage();
        }
    }
    
    // 调整文本区域高度
    function adjustTextareaHeight() {
        elements.messageInput.style.height = 'auto';
        elements.messageInput.style.height = Math.min(elements.messageInput.scrollHeight, 120) + 'px';
    }
    
    // 发送消息（核心：用户纯文本，AI Markdown）
    async function sendMessage() {
        const userMessage = elements.messageInput.value.trim();
        if (!userMessage) return;
        
        // 禁用输入和按钮
        elements.messageInput.disabled = true;
        elements.sendButton.disabled = true;
        
        // 1. 添加用户消息（纯文本渲染）
        addPlainTextMessage(userMessage, 'user');
        elements.messageInput.value = '';
        adjustTextareaHeight();
        
        // 隐藏之前的错误信息
        elements.errorMessage.style.display = 'none';
        
        try {
            // 显示AI正在输入的状态
            showTypingIndicator();
            
            // 构造API请求地址（处理特殊字符）
            const apiUrl = `${config.apiBaseUrl}/${encodeURIComponent(userMessage)}`;
            
            // 调用API
            const response = await fetch(apiUrl, {
                method: 'GET',
                headers: {
                    'Content-Type': 'application/json',
                    'X-User-ID': config.userId
                }
            });
            
            if (!response.ok) {
                throw new Error(`API请求失败，状态码: ${response.status}`);
            }
            
            // 获取AI回复（假设为Markdown格式的纯文本）
            const aiReply = await response.text() || '抱歉，未获取到有效回复';
            
            // 2. 添加AI消息（Markdown解析渲染）
            removeTypingIndicator();
            addMarkdownMessage(aiReply, 'ai');
            
            // 保存聊天记录
            saveChatHistory();
        } catch (error) {
            // 错误处理
            removeTypingIndicator();
            showError('发送失败: ' + error.message);
            console.error('API请求错误:', error);
        } finally {
            // 重新启用输入和按钮
            elements.messageInput.disabled = false;
            elements.sendButton.disabled = false;
            elements.messageInput.focus();
        }
    }
    
    /**
     * 纯文本消息渲染（用户输入专用）
     * @param {string} text - 纯文本内容
     * @param {string} sender - 发送者（仅user）
     */
    function addPlainTextMessage(text, sender) {
        const messageElement = document.createElement('div');
        messageElement.classList.add('message', `${sender}-message`);
        // 用textContent确保纯文本渲染，避免解析任何HTML/Markdown
        messageElement.textContent = text;
        
        const timeElement = document.createElement('div');
        timeElement.classList.add('message-time');
        timeElement.textContent = getCurrentTime();
        messageElement.appendChild(timeElement);
        
        elements.chatMessages.appendChild(messageElement);
        scrollToBottom();
    }
    
    /**
     * Markdown消息渲染（AI回复专用）
     * @param {string} markdownText - AI返回的Markdown格式文本
     * @param {string} sender - 发送者（仅ai）
     */
    function addMarkdownMessage(markdownText, sender) {
        // 1. Markdown解析为HTML
        const rawHtml = marked.parse(markdownText);
        // 2. 净化HTML，防止XSS攻击
        const safeHtml = DOMPurify.sanitize(rawHtml);
        
        const messageElement = document.createElement('div');
        messageElement.classList.add('message', `${sender}-message`);
        // 用innerHTML插入解析后的安全HTML
        messageElement.innerHTML = safeHtml;
        
        const timeElement = document.createElement('div');
        timeElement.classList.add('message-time');
        timeElement.textContent = getCurrentTime();
        messageElement.appendChild(timeElement);
        
        elements.chatMessages.appendChild(messageElement);
        scrollToBottom();
    }
    
    // 获取当前时间（格式：HH:MM）
    function getCurrentTime() {
        const now = new Date();
        return `${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}`;
    }
    
    // 显示AI正在输入的状态
    function showTypingIndicator() {
        const typingElement = document.createElement('div');
        typingElement.id = 'typing-indicator';
        typingElement.classList.add('message-typing');
        
        for (let i = 0; i < 3; i++) {
            const dot = document.createElement('div');
            dot.classList.add('typing-dot');
            typingElement.appendChild(dot);
        }
        
        elements.chatMessages.appendChild(typingElement);
        scrollToBottom();
    }
    
    // 移除输入指示器
    function removeTypingIndicator() {
        const typingIndicator = document.getElementById('typing-indicator');
        if (typingIndicator) {
            elements.chatMessages.removeChild(typingIndicator);
        }
    }
    
    // 显示错误信息
    function showError(message) {
        elements.errorMessage.textContent = message;
        elements.errorMessage.style.display = 'block';
    }
    
    // 滚动到底部
    function scrollToBottom() {
        elements.chatMessages.scrollTop = elements.chatMessages.scrollHeight;
    }
    
    // 保存聊天记录（包含AI的Markdown解析后HTML）
    function saveChatHistory() {
        const messages = elements.chatMessages.innerHTML;
        localStorage.setItem('chatHistory', messages);
    }
    
    // 从本地存储加载聊天记录
    function loadChatHistory() {
        const savedMessages = localStorage.getItem('chatHistory');
        if (savedMessages) {
            elements.chatMessages.innerHTML = savedMessages;
            scrollToBottom();
        }
    }
    
    // 暴露公共方法
    return {
        init: init
    };
})();

// 页面DOM加载完成后初始化
document.addEventListener('DOMContentLoaded', ChatModule.init);