package app;

import model.Necklace;
import model.NecklaceBase;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

public class NecklaceWrapperTest {

    @Test
    public void testWrapperGetSet() {
        Necklace n1 = new Necklace(new ArrayList<>(), new NecklaceBase("Silver", 10.0, 500.0));
        NecklaceWrapper wrapper = new NecklaceWrapper(n1);
        assertSame(n1, wrapper.getCurrentNecklace());

        Necklace n2 = new Necklace(new ArrayList<>(), new NecklaceBase("Gold", 15.0, 1500.0));
        wrapper.setCurrentNecklace(n2);
        assertSame(n2, wrapper.getCurrentNecklace());
    }
}
