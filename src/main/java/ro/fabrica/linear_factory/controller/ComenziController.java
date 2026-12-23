package ro.fabrica.linear_factory.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ro.fabrica.linear_factory.exceptii.DateInvalideException;
import ro.fabrica.linear_factory.exceptii.ResursaInexistentaException;
import ro.fabrica.linear_factory.exceptii.StareInvalidaException;
import ro.fabrica.linear_factory.exceptii.StocInsuficientException;
import ro.fabrica.linear_factory.model.Comanda;
import ro.fabrica.linear_factory.model.RezultatAlocare;
import ro.fabrica.linear_factory.service.FabricaService;

import java.net.CookieManager;

public class ComenziController {

    private final FabricaService fabricaService;

    public ComenziController(FabricaService fabricaService){
        this.fabricaService = fabricaService;
    }

    @GetMapping("/")
    public String radacina(){
        return "redirect:/comenzi";
    }

    @GetMapping("/comenzi")
    public String listaComenzi(Model model){
        model.addAttribute("comenzi",fabricaService.getToateComenzile());
        return "comenzi";
    }

    @PostMapping("/comenzi/plaseaza")
    public String plaseazaComenzi(@RequestParam String numeClient,
                                  @RequestParam int lungimeMm,
                                  @RequestParam int cantitate,
                                  RedirectAttributes redirectAttributes){
        try{
            Comanda comanda = fabricaService.plaseazaComandaBestFit(numeClient,lungimeMm,cantitate);
            RezultatAlocare rez = comanda.getRezultatAlocare();
            String detalii = (rez == null) ? "" :
                    " | Deseu: " + rez.getDeseuTotalMm() + " mm | Resturi refolosibile: "
                            + rez.getResturiRefolosibile().size();
            redirectAttributes.addFlashAttribute("mesajSucces",
                    "Comanda " + comanda.getId() + " (" + cantitate + " x " + lungimeMm
                            + " mm) a fost plasata prin Best-Fit." + detalii);
        } catch (DateInvalideException | StocInsuficientException e){
            redirectAttributes.addFlashAttribute("mesajEroare",e.getMessage());
        }
        return "redirect:/comenzi";
    }
    @PostMapping("/comenzi/{id}/finalizeaza")
    public String finalizeazaComanda(@PathVariable String id,
                                     RedirectAttributes redirectAttributes){
        try{
            fabricaService.finalieazaComanda(id);
            redirectAttributes.addFlashAttribute("mesajSucces",
                    "Comanda " + id + " a fost finalizata.");
        } catch (ResursaInexistentaException | StareInvalidaException e){
            redirectAttributes.addFlashAttribute("mesajEroare",e.getMessage());
        }
        return "redirect:/comenzi";
    }

    @PostMapping("/comenzi/{id}/anuleaza")
    public String anuleazaComanda(@PathVariable String id,
                                  RedirectAttributes redirectAttributes){
        try{
            fabricaService.anuleazaComanda(id);
            redirectAttributes.addFlashAttribute("mesajSucces",
                    "Comanda " + id + " a fost anulata, iar barele au revenit in stocul disponibil.");
        } catch (ResursaInexistentaException | StareInvalidaException e){
            redirectAttributes.addFlashAttribute("mesajEroare",e.getMessage());
        }
        return "redirect:/comenzi";
    }

}
