import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

public class PersonTest {

    @Test
    public void verifyEqualsAndHashCode() {
        // Перевіряє симетричність, рефлексивність, транзитивність та узгодженість з hashCode
        EqualsVerifier.simple().forClass(Person.class).verify();
    }
}