package br.ufba.mata76.chamados.controller;

import br.ufba.mata76.chamados.dto.ChamadoRequestDTO;
import br.ufba.mata76.chamados.dto.ChamadoResponseDTO;
import br.ufba.mata76.chamados.dto.ResumoChamadosDTO;
import br.ufba.mata76.chamados.service.ChamadoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/chamados")
public class ChamadoController {

    private final ChamadoService chamadoService;

    public ChamadoController(ChamadoService chamadoService) {
        this.chamadoService = chamadoService;
    }

    @GetMapping
    public ResponseEntity<List<ChamadoResponseDTO>> listarTodos() {
        return ResponseEntity.ok(chamadoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChamadoResponseDTO> buscarPorId(@PathVariable Long id) {
        return chamadoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/setor")
    public ResponseEntity<List<ChamadoResponseDTO>> filtrarPorSetor(@RequestParam String nome) {
        return ResponseEntity.ok(chamadoService.filtrarPorSetor(nome));
    }

    @GetMapping("/prioridade")
    public ResponseEntity<List<ChamadoResponseDTO>> filtrarPorPrioridade(@RequestParam String nivel) {
        return ResponseEntity.ok(chamadoService.filtrarPorPrioridade(nivel));
    }

    @GetMapping("/busca")
    public ResponseEntity<List<ChamadoResponseDTO>> buscarPorTitulo(@RequestParam String texto) {
        return ResponseEntity.ok(chamadoService.buscarPorTitulo(texto));
    }

    @GetMapping("/criticos")
    public ResponseEntity<List<ChamadoResponseDTO>> listarCriticos() {
        return ResponseEntity.ok(chamadoService.listarCriticos());
    }

    @GetMapping("/resumo")
    public ResponseEntity<ResumoChamadosDTO> obterResumo() {
        return ResponseEntity.ok(chamadoService.obterResumo());
    }

    @PostMapping
    public ResponseEntity<ChamadoResponseDTO> cadastrarChamado(@RequestBody ChamadoRequestDTO novoChamado) {
        ChamadoResponseDTO criado = chamadoService.cadastrar(novoChamado);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ChamadoResponseDTO> atualizarChamado(
            @PathVariable Long id,
            @RequestBody ChamadoRequestDTO dadosAtualizados) {
        return chamadoService.atualizar(id, dadosAtualizados)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirChamado(@PathVariable Long id) {
        boolean excluido = chamadoService.excluir(id);
        if (!excluido) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
