import com.google.gson.Gson;

// Завдання 2.1

public class Main {
    public static void main(String[] args) {
        Gson gson = new Gson();

        // a. Створення екземпляра Person
        Person originalPerson = new Person("Діана", "Тесля", 20);
        System.out.println("a. Початковий об'єкт: " + originalPerson);

        // b. Конвертація в JSON
        String jsonString = gson.toJson(originalPerson);
        System.out.println("b. JSON рядок: " + jsonString);

        // c. Конвертація назад в об'єкт
        Person deserializedPerson = gson.fromJson(jsonString, Person.class);
        System.out.println("c. Одержаний об'єкт: " + deserializedPerson);

        // d. Перевірка методом equals
        boolean isEqual = originalPerson.equals(deserializedPerson);
        System.out.println("d. Результат originalPerson.equals(deserializedPerson): " + isEqual);
    }
}