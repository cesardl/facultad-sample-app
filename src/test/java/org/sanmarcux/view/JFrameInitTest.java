package org.sanmarcux.view;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.sanmarcux.init.DatabaseTestConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = DatabaseTestConfig.class)
public class JFrameInitTest {

    @Autowired
    private JFrameInit frame;

    @Test
    public void testShowMainFrame() {
        assertNotNull(frame);
    }
}
