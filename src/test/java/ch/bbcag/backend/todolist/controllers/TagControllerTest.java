package ch.bbcag.backend.todolist.controllers;

import ch.bbcag.backend.todolist.tag.Tag;
import ch.bbcag.backend.todolist.tag.TagController;
import ch.bbcag.backend.todolist.tag.TagService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = TagController.class)
@AutoConfigureMockMvc(addFilters = false)
public class TagControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TagService tagService;

    @Test
    public void checkPost_whenValidNewItem_thenIsCreated() throws Exception {

        Tag tag = new Tag();
        tag.setId(1L);
        tag.setName("Test");
        Mockito.when(tagService.insert(Mockito.any(Tag.class))).thenReturn(tag);

        mockMvc.perform(MockMvcRequestBuilders.post(TagController.PATH)
                        .contentType("application/json")
                        .content("""
                                {
                                    "name": "Test"
                                }
                        """))
                // 3. Überprüfung der Ergebnisse
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Test")));
    }

    @Test
    public void checkPost_whenInvalidItem_thenIsConflict() throws Exception {

        // 1. Mockito Mocking
        Mockito.when(tagService.insert(any(Tag.class))).thenThrow(DataIntegrityViolationException.class);

        // 2. Ausführung des Tests mit mockMvc
        mockMvc.perform(post(TagController.PATH)
                        .contentType("application/json")
                        .content("""
                                {
                                    "wrongFieldName": "Item1"
                                }
                        """))
                // 3. Überprüfung der Ergebnisse
                .andExpect(status().isConflict());
    }
}
