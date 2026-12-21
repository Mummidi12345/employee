package com.practice.employee;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class EmployeeControllerTest {
  @Autowired MockMvc mvc;
  @Test void createsAndListsEmployee() throws Exception {
    mvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
      .content("{\"name\":\"Asha\",\"email\":\"asha@example.com\",\"role\":\"Developer\"}"))
      .andExpect(status().isCreated()).andExpect(jsonPath("$.id").exists());
    mvc.perform(get("/api/employees")).andExpect(status().isOk()).andExpect(jsonPath("$[0].name").value("Asha"));
  }
  @Test void rejectsInvalidEmployee() throws Exception {
    mvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
      .content("{\"name\":\"\",\"email\":\"bad\",\"role\":\"DBA\"}"))
      .andExpect(status().isBadRequest());
  }
}
