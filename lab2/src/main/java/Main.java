import com.google.gson.Gson;

public class Main {
    public static void main(String[] args) {
        Gson gson = new Gson();

        Person originalPerson = new Person("Diana", "Teslia", 19);
        System.out.println("a. Initial object: " + originalPerson);

        String jsonString = gson.toJson(originalPerson);
        System.out.println("b. JSON string: " + jsonString);

        Person deserializedPerson = gson.fromJson(jsonString, Person.class);
        System.out.println("c. Received object: " + deserializedPerson);

        boolean isEqual = originalPerson.equals(deserializedPerson);
        System.out.println("d. Result of originalPerson.equals(deserializedPerson): " + isEqual);
    }
}