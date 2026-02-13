package online.domiknefora;

import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;

import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class App {

    public static void main(String[] args) throws Exception {

        String token = mustEnv("BOT_TOKEN");

        TelegramClient client = new OkHttpTelegramClient(token);

        TelegramBotsLongPollingApplication app =
                new TelegramBotsLongPollingApplication();

        app.registerBot(token, new SimpleConsumer(client));

        System.out.println("Bot started (simple new API)");

        // чтобы Render / JVM не завершались
        Thread.currentThread().join();
    }

    private static String mustEnv(String key) {
        String v = System.getenv(key);
        if (v == null || v.isEmpty()) {
            throw new IllegalStateException("Missing env var: " + key);
        }
        return v.trim();
    }

    // === САМЫЙ ПРОСТОЙ CONSUMER ===
    static class SimpleConsumer implements LongPollingSingleThreadUpdateConsumer {

        private final TelegramClient client;

        SimpleConsumer(TelegramClient client) {
            this.client = client;
        }

        @Override
        public void consume(Update update) {
            if (!update.hasMessage() || !update.getMessage().hasText()) return;

            long chatId = update.getMessage().getChatId();
            String text = update.getMessage().getText();

            try {
                if (text.equals("/start")) {
                    send(chatId, "Привет! Бот на новом API запущен ✅");
                } else {
                    send(chatId, "Ты написал: " + text);
                }
            } catch (TelegramApiException e) {
                e.printStackTrace();
            }
        }

        private void send(long chatId, String text)
                throws TelegramApiException {

            SendMessage msg = SendMessage.builder()
                    .chatId(String.valueOf(chatId))
                    .text(text)
                    .build();

            client.execute(msg);
        }
    }
}