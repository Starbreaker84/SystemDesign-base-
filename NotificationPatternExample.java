import java.util.ArrayList;
import java.util.List;

// 1. Абстракция "Канал уведомлений" (задаёт единый пайплайн: нормализация -> отправка)
abstract class NotificationChannel {

    // Шаблонный метод: гарантирует, что перед отправкой сообщение всегда будет нормализовано
    public final void notifyUser(String recipient, String rawMessage) {
        String preparedMessage = normalize(rawMessage);
        deliver(recipient, preparedMessage);
    }

    // Приведение текста к требованиям и ограничениям конкретного канала
    protected abstract String normalize(String rawMessage);

    // Непосредственная отправка подготовленного сообщения
    protected abstract void deliver(String recipient, String preparedMessage);
}

// 2. Конкретный канал: SMS (жёсткий лимит длины и удаление переносов строк)
class SmsChannel extends NotificationChannel {
    private static final int MAX_SMS_LENGTH = 70;

    @Override
    protected String normalize(String rawMessage) {
        String singleLine = rawMessage.replaceAll("\\s+", " ").trim();
        if (singleLine.length() > MAX_SMS_LENGTH) {
            return singleLine.substring(0, MAX_SMS_LENGTH - 3) + "...";
        }
        return singleLine;
    }

    @Override
    protected void deliver(String recipient, String preparedMessage) {
        System.out.println("[SMS -> " + recipient + "]: " + preparedMessage);
    }
}

// 3. Конкретный канал: Email (форматирование в структуру письма с заголовком и подписью)
class EmailChannel extends NotificationChannel {
    @Override
    protected String normalize(String rawMessage) {
        return "Здравствуйте!\n\n" + rawMessage.trim() + "\n\nС уважением, Служба поддержки.";
    }

    @Override
    protected void deliver(String recipient, String preparedMessage) {
        System.out.println("[EMAIL -> " + recipient + "]:\n" + preparedMessage + "\n---");
    }
}

// 4. Конкретный канал: Telegram (экранирование спецсимволов и добавление акцентного тега)
class TelegramChannel extends NotificationChannel {
    @Override
    protected String normalize(String rawMessage) {
        String escaped = rawMessage.replace("<", "&lt;").replace(">", "&gt;");
        return "🔔 *Уведомление:* " + escaped;
    }

    @Override
    protected void deliver(String recipient, String preparedMessage) {
        System.out.println("[TELEGRAM -> @" + recipient + "]: " + preparedMessage);
    }
}

// 5. Координатор рассылок (Dispatcher)
class NotificationDispatcher {
    private final List<NotificationChannel> channels = new ArrayList<>();

    public void registerChannel(NotificationChannel channel) {
        channels.add(channel);
    }

    public void broadcast(String recipient, String message) {
        for (NotificationChannel channel : channels) {
            channel.notifyUser(recipient, message);
        }
    }
}

public class NotificationPatternExample {
    public static void main(String[] args) {
        NotificationDispatcher dispatcher = new NotificationDispatcher();
        dispatcher.registerChannel(new SmsChannel());
        dispatcher.registerChannel(new TelegramChannel());
        dispatcher.registerChannel(new EmailChannel());

        String alertText = "Ваш платёж по кредиту <№4051> успешно зачислен. Спасибо, что пользуетесь сервисом!";
        dispatcher.broadcast("ivan_petrov", alertText);
    }
}
