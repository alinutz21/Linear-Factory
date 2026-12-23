package ro.fabrica.linear_factory.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ro.fabrica.linear_factory.exceptii.DateInvalideException;
import ro.fabrica.linear_factory.exceptii.ResursaInexistentaException;
import ro.fabrica.linear_factory.exceptii.StareInvalidaException;
import ro.fabrica.linear_factory.model.BaraSina;
import ro.fabrica.linear_factory.service.FabricaService;

import java.util.ArrayList;

@Controller
@RequestMapping("/stoc")
public class StocController {

    private final FabricaService fabricaService;

    public StocController(FabricaService fabricaService) {
        this.fabricaService = fabricaService;
    }

    @GetMapping
    public String listaStoc(Model model) {
        model.addAttribute("bare", fabricaService.getToateBarele());
        model.addAttribute("bareSortateRbt", fabricaService.getBareDisponibileSortate());
        model.addAttribute("materiale", new ArrayList<>(fabricaService.getMaterialeDisponibile()));
        model.addAttribute("neconformitati", fabricaService.executaAuditConformitate());
        return "stoc";
    }

    @PostMapping("/adauga")
    public String adaugaBara(@RequestParam String cod,
                             @RequestParam String material,
                             @RequestParam int lungimeMm,
                             RedirectAttributes redirectAttributes) {
        try {
            BaraSina bara = fabricaService.adaugaBaraStoc(cod, material, lungimeMm);
            redirectAttributes.addFlashAttribute("mesajSucces",
                    "Bara " + bara.getCod() + " (" + bara.getLungimeMm()
                            + " mm) a fost adaugata in stoc si in arborele Best-Fit.");
        } catch (DateInvalideException e) {
            redirectAttributes.addFlashAttribute("mesajEroare", e.getMessage());
        }
        return "redirect:/stoc";
    }

    @PostMapping("/{cod}/sterge")
    public String stergeBara(@PathVariable String cod,
                             RedirectAttributes redirectAttributes) {
        try {
            fabricaService.stergeBaraStoc(cod);
            redirectAttributes.addFlashAttribute("mesajSucces",
                    "Bara " + cod + " a fost stearsa din stoc.");
        } catch (ResursaInexistentaException | StareInvalidaException e) {
            redirectAttributes.addFlashAttribute("mesajEroare", e.getMessage());
        }
        return "redirect:/stoc";
    }
}