package util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonSerializer;
import com.google.gson.JsonPrimitive;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class JsonHandler {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private static final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (src, typeOfSrc, context) ->
                    new JsonPrimitive(src.format(DATE_FORMATTER)))
            .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, typeOfT, context) ->
                    LocalDate.parse(json.getAsString(), DATE_FORMATTER))

            .registerTypeAdapter(LocalDateTime.class, (JsonSerializer<LocalDateTime>) (src, typeOfSrc, context) ->
                    new JsonPrimitive(src.format(DATE_TIME_FORMATTER)))
            .registerTypeAdapter(LocalDateTime.class, (JsonDeserializer<LocalDateTime>) (json, typeOfT, context) ->
                    LocalDateTime.parse(json.getAsString(), DATE_TIME_FORMATTER))

            .setPrettyPrinting()
            .create();

    public static <T> void saveEntries(List<T> entries, String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            gson.toJson(entries, writer);
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении данных в файл: " + filePath);
            e.printStackTrace();
        }
    }

    public static <T> List<T> loadEntries(String filePath, Class<T[]> classType) {
        try (FileReader reader = new FileReader(filePath)) {
            T[] array = gson.fromJson(reader, classType);
            return array != null ? new ArrayList<>(Arrays.asList(array)) : new ArrayList<>();
        } catch (IOException e) {
            System.out.println("Файл еще не создан или не найден: " + filePath);
            return new ArrayList<>();
        } catch (com.google.gson.JsonSyntaxException e) {
            System.out.println("Ошибка формата JSON в файле: " + filePath);
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}