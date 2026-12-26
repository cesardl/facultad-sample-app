package org.sanmarcux.dao.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sanmarcux.beans.Teacher;
import org.sanmarcux.dao.TeacherDAO;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.sanmarcux.PojoFake.*;

public class TeacherDAOImplTest {

    private TeacherDAO dao;
    private EmbeddedDatabase db;

    @BeforeEach
    public void setUp() {
        // creates an HSQL in-memory database populated from default scripts
        // classpath:schema.sql and classpath:data.sql
        db = new EmbeddedDatabaseBuilder()
                .setType(EmbeddedDatabaseType.H2)
                .generateUniqueName(true)
                .addScripts("data/script_student.sql", "data/script_teacher.sql")
                .build();

        dao = new TeacherDAOImpl(db);
    }

    @Test
    public void testSelectAll() {
        List<Teacher> result = dao.selectAll();
        assertFalse(result.isEmpty());
        assertEquals(3, result.size());
    }

    @Test
    public void testSelectByCode() {
        Teacher teacher = dao.selectByCode("212696");
        assertNotNull(teacher);
    }

    @Test
    public void testSelectNames() {
        List<Teacher> result = dao.selectNames();
        assertFalse(result.isEmpty());
        assertEquals(3, result.size());
    }

    @Test
    public void testInsert() {
        Teacher teacher = fakeTeacher();

        int result = dao.insert(teacher);
        assertEquals(1, result);

        Teacher entity = dao.selectByCode(CODE);
        assertNotNull(entity.getId());
        assertNotNull(entity.getCode());
        assertNotNull(entity.getNames());
        assertNotNull(entity.getEmail());
        assertNotNull(entity.getBirthday());

        assertEquals(CODE, entity.getCode());
        assertEquals(NAME, entity.getNames());
        assertEquals(EMAIL, entity.getEmail());
    }

    @Test
    public void testInsertDuplicateCodeViolatesUniqueConstraint() {
        // corner case: two inserts racing for the same teacher code -
        // the UNIQUE constraint on cod_prof is the actual defense, not the
        // existsCode() check the dialog does beforehand
        Teacher teacher = fakeTeacher();
        teacher.setCode("212963"); // already used by the seed data

        assertThrows(DataIntegrityViolationException.class, () -> dao.insert(teacher));
    }

    @Test
    public void testInsertNullBirthdayRejected() {
        // corner case: insert() is a public DAO contract, callable without
        // going through the dialog's validateData() null-check first
        Teacher teacher = fakeTeacher();
        teacher.setBirthday(null);

        try {
            dao.insert(teacher);
            fail("expected NullPointerException for missing birthday");
        } catch (NullPointerException e) {
            assertEquals("birthday is required", e.getMessage());
        }
    }

    @Test
    public void testUpdate() {
        Teacher teacher = fakeTeacher();
        teacher.setId(1);
        teacher.setCode("212399");
        teacher.setNames(NAME);
        teacher.setEmail(EMAIL);

        int result = dao.update(teacher);
        assertEquals(1, result);

        Teacher entity = dao.selectByCode("212399");
        assertNotNull(entity.getNames());
        assertNotNull(entity.getEmail());
        assertEquals(NAME, entity.getNames());
        assertEquals(EMAIL, entity.getEmail());
    }

    @Test
    public void testFindAssignedStudents() {
        int result = dao.findAssignedStudents("212963");

        assertEquals(3, result);
    }

    @Test
    public void testDelete() {
        Teacher teacher = new Teacher();
        teacher.setCode("212963");

        int result = dao.delete(teacher);
        assertEquals(1, result);

        assertThrows(EmptyResultDataAccessException.class, () -> dao.selectByCode("212963"));
    }

    @Test
    public void testSelectIdByCode() {
        int result = dao.selectIdByCode("212456");
        assertEquals(3, result);
    }

    @AfterEach
    public void tearDown() {
        db.shutdown();
    }
}
