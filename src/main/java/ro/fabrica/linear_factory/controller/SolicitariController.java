package ro.fabrica.linear_factory.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ro.fabrica.linear_factory.enums.Prioritate;
import ro.fabrica.linear_factory.enums.RolAngajat;
import ro.fabrica.linear_factory.enums.StatusCerere;
import ro.fabrica.linear_factory.enums.StatusTichet;
import ro.fabrica.linear_factory.enums.TipReferinta;
import ro.fabrica.linear_factory.enums.TipTest;
import ro.fabrica.linear_factory.enums.VerdictEvaluare;
import ro.fabrica.linear_factory.exceptii.DateInvalideException;
import ro.fabrica.linear_factory.exceptii.ResursaInexistentaException;
import ro.fabrica.linear_factory.exceptii.StareInvalidaException;
import ro.fabrica.linear_factory.model.CerereLaborator;
import ro.fabrica.linear_factory.model.Solicitare;
import ro.fabrica.linear_factory.model.TichetAsistenta;
import ro.fabrica.linear_factory.service.FabricaService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/solicitari")
public class SolicitariController {

    private final FabricaService fabricaService;

    public SolicitariController(FabricaService fabricaService) {
        this.fabricaService = fabricaService;
    }

    @GetMapping
    public String listaSolicitari(
            @RequestParam(required = false) Prioritate prioritate,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String idMasinarie,
            Model model) {

        List<Solicitare> listaSolicitari;
        try {
            if (prioritate != null || (status != null && !status.isBlank())) {
                listaSolicitari = (status == null || status.isBlank())
                        ? fabricaService.filtreazaSolicitari(prioritate)
                        : fabricaService.filtreazaSolicitari(prioritate, status);
            } else {
                listaSolicitari = new ArrayList<>(fabricaService.getToateSolicitarile());
            }
        } catch (DateInvalideException e) {
            model.addAttribute("mesajEroare", e.getMessage());
            listaSolicitari = new ArrayList<>(fabricaService.getToateSolicitarile());
        }

        if (idMasinarie != null && !idMasinarie.isBlank()) {
            try {
                Set<String> idTichete = new LinkedHashSet<>();
                for (TichetAsistenta tichet : fabricaService.filtreazaTicheteDupaMasinarie(idMasinarie)) {
                    idTichete.add(tichet.getId());
                }
                listaSolicitari.removeIf(solicitare -> !idTichete.contains(solicitare.getId()));
            } catch (DateInvalideException | ResursaInexistentaException e) {
                model.addAttribute("mesajEroare", e.getMessage());
            }
        }

        Set<String> statusuriFiltru = new LinkedHashSet<>();
        for (StatusCerere sc : StatusCerere.values()) {
            statusuriFiltru.add(sc.name());
        }
        for (StatusTichet st : StatusTichet.values()) {
            statusuriFiltru.add(st.name());
        }

        model.addAttribute("solicitari", listaSolicitari);
        model.addAttribute("filtruPrioritate", prioritate);
        model.addAttribute("filtruStatus", status == null ? "" : status);
        model.addAttribute("filtruMasinarie", idMasinarie == null ? "" : idMasinarie);

        model.addAttribute("prioritati", Prioritate.values());
        model.addAttribute("roluri", RolAngajat.values());
        model.addAttribute("tipuriTest", TipTest.values());
        model.addAttribute("tipuriReferinta", TipReferinta.values());
        model.addAttribute("verdicte", VerdictEvaluare.values());
        model.addAttribute("statusuriTichet", StatusTichet.values());
        model.addAttribute("statusuriFiltru", statusuriFiltru);
        model.addAttribute("masinarii", fabricaService.getToateMasinariile());
        model.addAttribute("comenzi", fabricaService.getToateComenzile());

        return "solicitari";
    }

    @PostMapping("/cerere")
    public String creeazaCerere(
            @RequestParam String descriere,
            @RequestParam(required = false) Prioritate prioritate,
            @RequestParam(required = false) RolAngajat rolInitiator,
            @RequestParam(required = false) TipTest tipTest,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate termenLimita,
            @RequestParam(required = false) TipReferinta tipReferinta,
            @RequestParam String idReferinta,
            RedirectAttributes redirectAttributes) {
        try {
            CerereLaborator cerere = fabricaService.creeazaCerereLaborator(
                    descriere, prioritate, rolInitiator, tipTest, termenLimita, tipReferinta, idReferinta
            );
            redirectAttributes.addFlashAttribute("mesajSucces",
                    "Cererea de laborator " + cerere.getId() + " a fost inregistrata.");
        } catch (DateInvalideException | ResursaInexistentaException e) {
            redirectAttributes.addFlashAttribute("mesajEroare", e.getMessage());
        }
        return "redirect:/solicitari";
    }

    @PostMapping("/cerere/{id}/evalueaza")
    public String evalueazaCerere(
            @PathVariable String id,
            @RequestParam(required = false) VerdictEvaluare verdict,
            @RequestParam(required = false, defaultValue = "") String observatii,
            RedirectAttributes redirectAttributes) {
        try {
            CerereLaborator cerere = fabricaService.evalueazaCerere(id, verdict, observatii);
            redirectAttributes.addFlashAttribute("mesajSucces",
                    "Cererea " + cerere.getId() + " a fost evaluata: " + verdict + ".");
        } catch (ResursaInexistentaException | StareInvalidaException | DateInvalideException e) {
            redirectAttributes.addFlashAttribute("mesajEroare", e.getMessage());
        }
        return "redirect:/solicitari";
    }

    @PostMapping("/tichet")
    public String creeazaTichet(
            @RequestParam String idMasinarie,
            @RequestParam String descriere,
            @RequestParam(required = false) Prioritate prioritate,
            @RequestParam(required = false) RolAngajat rolInitiator,
            RedirectAttributes redirectAttributes) {
        try {
            TichetAsistenta tichet = fabricaService.creeazaTichetAsistenta(
                    idMasinarie, descriere, prioritate, rolInitiator
            );
            redirectAttributes.addFlashAttribute("mesajSucces",
                    "Tichetul de asistenta " + tichet.getId() + " a fost creat pentru " + idMasinarie.trim() + ".");
        } catch (DateInvalideException | ResursaInexistentaException | StareInvalidaException e) {
            redirectAttributes.addFlashAttribute("mesajEroare", e.getMessage());
        }
        return "redirect:/solicitari";
    }

    @PostMapping("/tichet/{id}/actualizeaza")
    public String actualizeazaTichet(
            @PathVariable String id,
            @RequestParam(required = false) StatusTichet status,
            @RequestParam(required = false, defaultValue = "") String rezolutie,
            RedirectAttributes redirectAttributes) {
        try {
            TichetAsistenta tichet = fabricaService.actualizeazaTichet(id, status, rezolutie);
            redirectAttributes.addFlashAttribute("mesajSucces",
                    "Tichetul " + tichet.getId() + " a fost trecut in status " + status + ".");
        } catch (ResursaInexistentaException | DateInvalideException e) {
            redirectAttributes.addFlashAttribute("mesajEroare", e.getMessage());
        }
        return "redirect:/solicitari";
    }
}