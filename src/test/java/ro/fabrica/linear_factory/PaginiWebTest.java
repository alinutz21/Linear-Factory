package ro.fabrica.linear_factory;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PaginiWebTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void paginilePrincipaleSeRandeaza() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/comenzi"));
        mockMvc.perform(get("/stoc")).andExpect(status().isOk());
        mockMvc.perform(get("/comenzi")).andExpect(status().isOk());
        mockMvc.perform(get("/solicitari")).andExpect(status().isOk());
        mockMvc.perform(get("/solicitari").param("idMasinarie", "M-02").param("prioritate", "CRITICA"))
                .andExpect(status().isOk());
    }
}
