package com.wtn.students;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("demo")
class StudentControllerTest {
    @Autowired MockMvc mvc;
    @Test void crud() throws Exception {
        String body="""
            {"studentId":99,"studentName":"Anu","department":"CSE","email":"anu@example.com","marks":85}
            """;
        mvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated());
        mvc.perform(get("/students/99")).andExpect(status().isOk()).andExpect(jsonPath("$.studentName").value("Anu"));
        mvc.perform(get("/students")).andExpect(status().isOk());
        mvc.perform(put("/students/99").contentType(MediaType.APPLICATION_JSON).content(body.replace("85","90"))).andExpect(status().isOk()).andExpect(jsonPath("$.marks").value(90));
        mvc.perform(delete("/students/99")).andExpect(status().isNoContent());
        mvc.perform(get("/students/99")).andExpect(status().isNotFound());
    }
    @Test void validation() throws Exception {
        mvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isBadRequest());
    }
}
