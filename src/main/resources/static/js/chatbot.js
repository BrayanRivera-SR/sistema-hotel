/* chatbot.js */
document.addEventListener('DOMContentLoaded', () => {
    // Inject HTML
    const chatbotHTML = `
        <div class="chatbot-bubble" id="chatbotBubble">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="color: white;"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"></path></svg>
        </div>
        <div class="chatbot-window" id="chatbotWindow">
            <div class="chatbot-header">
                <h3>Asistente Arena</h3>
                <span class="close-btn" id="closeChat">&times;</span>
            </div>
            <div class="chatbot-messages" id="chatbotMessages">
                <div class="message bot">¡Hola! Soy tu asistente del Hotel Arena. ¿En qué puedo ayudarte hoy? Puedo ayudarte a consultar disponibilidad o realizar una reserva.</div>
            </div>
            <div class="chatbot-input">
                <input type="text" id="chatInput" placeholder="Escribe un mensaje..." autocomplete="off">
                <button id="sendChat">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="22" y1="2" x2="11" y2="13"></line><polygon points="22 2 15 22 11 13 2 9 22 2"></polygon></svg>
                </button>
            </div>
        </div>
    `;
    document.body.insertAdjacentHTML('beforeend', chatbotHTML);

    const bubble = document.getElementById('chatbotBubble');
    const window = document.getElementById('chatbotWindow');
    const closeBtn = document.getElementById('closeChat');
    const sendBtn = document.getElementById('sendChat');
    const input = document.getElementById('chatInput');
    const messagesContainer = document.getElementById('chatbotMessages');

    bubble.addEventListener('click', () => {
        window.classList.toggle('active');
        if (window.classList.contains('active')) {
            input.focus();
        }
    });

    closeBtn.addEventListener('click', () => {
        window.classList.remove('active');
    });

    const addMessage = (text, sender) => {
        const div = document.createElement('div');
        div.classList.add('message', sender);
        div.innerHTML = sender === 'bot' ? marked.parse(text) : text;
        messagesContainer.appendChild(div);
        messagesContainer.scrollTop = messagesContainer.scrollHeight;
    };

    const showTyping = () => {
        const typingDiv = document.createElement('div');
        typingDiv.className = 'typing-indicator';
        typingDiv.id = 'typingIndicator';
        typingDiv.innerHTML = '<span></span><span></span><span></span>';
        messagesContainer.appendChild(typingDiv);
        messagesContainer.scrollTop = messagesContainer.scrollHeight;
    };

    const hideTyping = () => {
        const typing = document.getElementById('typingIndicator');
        if (typing) typing.remove();
    };

    const handleSend = async () => {
        const text = input.value.trim();
        if (!text) return;

        addMessage(text, 'user');
        input.value = '';

        showTyping();

        try {
            const response = await fetch(`/api/v1/chatbot/ask?prompt=${encodeURIComponent(text)}`);

            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(errorText || `Error ${response.status}: ${response.statusText}`);
            }

            const data = await response.text();
            hideTyping();
            addMessage(data, 'bot');
        } catch (error) {
            console.error('Chatbot error:', error);
            hideTyping();
            addMessage(`[DEBUG ERROR]: ${error.message}`, 'bot');
        }
    };

    sendBtn.addEventListener('click', handleSend);
    input.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') handleSend();
    });
});