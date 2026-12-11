package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    private static final String PATTERN_STRING = "(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})(\\s+)(.+)";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @Autowired
    private TelegramBot telegramBot;

    @Autowired
    private NotificationTaskRepository repository;

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {
        updates.forEach(update -> {
            logger.info("Processing update: {}", update);

            if (update.message() == null || update.message().text() == null) {
                return;
            }

            String text = update.message().text().trim();
            Long chatId = update.message().chat().id();

            if ("/start".equals(text)) {
                SendMessage sendWelcomingMessage = new SendMessage(chatId, "Дороу! Кошачий бот приветствует тебя в своей обители, мяу.");
                SendMessage sendWorkMessage = new SendMessage(chatId, "Ты почувствуешь многомерность этого мира. Отправь задачу Кошачьему боту в формате: *01.01.1234 15:00 Успешно совершить сражение на Омовже*");
                telegramBot.execute(sendWelcomingMessage);
                telegramBot.execute(sendWorkMessage);
            }
            else {
                Pattern pattern = Pattern.compile(PATTERN_STRING);
                Matcher matcher = pattern.matcher(text);

                if (matcher.matches()) {
                    String dateStr = matcher.group(1);
                    String messageText = matcher.group(3);

                    LocalDateTime dateTime = LocalDateTime.parse(dateStr, DATE_TIME_FORMATTER);
                    NotificationTask task = new NotificationTask(chatId, messageText, dateTime);
                    repository.save(task);

                    telegramBot.execute(new SendMessage(chatId, "Понятны твои смыслы. Неси их и дальше. Кошачий бот мяукнет в нужный момент. (перевод на официально-деловой: Задача успешно сохранена и будет восроизведена."));
                } else {
                    telegramBot.execute(new SendMessage(chatId, "Сущность многомерна, но не всеведуща. Используй следующий формат: 10.10.2027 10:00 Сварить кофе многоликий"));
                }
            }
        });
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

}
