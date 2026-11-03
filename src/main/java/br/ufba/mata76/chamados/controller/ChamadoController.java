package br.ufba.mata76.chamados.controller;

import br.ufba.mata76.chamados.model.Chamado;
import br.ufba.mata76.chamados.model.Prioridade;
import br.ufba.mata76.chamados.model.ResumoChamados;
import br.ufba.mata76.chamados.model.Status;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/chamados")
public class ChamadoController {

    private final List<Chamado> chamados = new ArrayList<>();
    private final AtomicLong geradorId = new AtomicLong(0);

    public ChamadoController() {
        carregarDadosIniciais();
    }

    private void carregarDadosIniciais() {
        chamados.add(new Chamado(geradorId.incrementAndGet(),
                "Impressora laser do setor não imprime",
                "Ana Paula Souza",
                "Financeiro",
                Prioridade.ALTA,
                Status.ABERTO));

        chamados.add(new Chamado(geradorId.incrementAndGet(),
                "Computador apresentando tela azul ao iniciar",
                "Carlos Eduardo Lima",
                "Financeiro",
                Prioridade.ALTA,
                Status.EM_ANDAMENTO));

        chamados.add(new Chamado(geradorId.incrementAndGet(),
                "Solicitação de acesso ao sistema de folha de pagamento",
                "Mariana Costa",
                "RH",
                Prioridade.MEDIA,
                Status.ABERTO));

        chamados.add(new Chamado(geradorId.incrementAndGet(),
                "Troca de toner da impressora multifuncional",
                "Roberto Alves",
                "RH",
                Prioridade.BAIXA,
                Status.RESOLVIDO));

        chamados.add(new Chamado(geradorId.incrementAndGet(),
                "Queda intermitente na conexão Wi-Fi da sala de reuniões",
                "Fernanda Rocha",
                "Comercial",
                Prioridade.ALTA,
                Status.ABERTO));

        chamados.add(new Chamado(geradorId.incrementAndGet(),
                "Instalação do pacote Office no novo notebook",
                "Lucas Mendes",
                "Comercial",
                Prioridade.BAIXA,
                Status.EM_ANDAMENTO));

        chamados.add(new Chamado(geradorId.incrementAndGet(),
                "Redefinição de senha de conta de e-mail corporativo",
                "Patrícia Gomes",
                "Jurídico",
                Prioridade.MEDIA,
                Status.RESOLVIDO));

        chamados.add(new Chamado(geradorId.incrementAndGet(),
                "Servidor de arquivos indisponível na rede interna",
                "Ricardo Oliveira",
                "TI",
                Prioridade.ALTA,
                Status.RESOLVIDO));

        chamados.add(new Chamado(geradorId.incrementAndGet(),
                "Leitor de código de barras sem comunicação USB",
                "Marcos Vinícius",
                "Logística",
                Prioridade.MEDIA,
                Status.EM_ANDAMENTO));

        chamados.add(new Chamado(geradorId.incrementAndGet(),
                "Configuração de VPN para trabalho remoto",
                "Juliana Martins",
                "Financeiro",
                Prioridade.BAIXA,
                Status.ABERTO));
    }

    @GetMapping
    public ResponseEntity<List<Chamado>> listarTodos() {
        return ResponseEntity.ok(chamados);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Chamado> buscarPorId(@PathVariable Long id) {
        return chamados.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/setor")
    public ResponseEntity<List<Chamado>> filtrarPorSetor(@RequestParam String nome) {
        String termo = nome == null ? "" : nome.trim();
        List<Chamado> resultado = chamados.stream()
                .filter(c -> c.getSetor() != null && c.getSetor().equalsIgnoreCase(termo))
                .collect(Collectors.toList());
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/prioridade")
    public ResponseEntity<List<Chamado>> filtrarPorPrioridade(@RequestParam String nivel) {
        String termo = nivel == null ? "" : nivel.trim();
        List<Chamado> resultado = chamados.stream()
                .filter(c -> c.getPrioridade() != null && c.getPrioridade().name().equalsIgnoreCase(termo))
                .collect(Collectors.toList());
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/busca")
    public ResponseEntity<List<Chamado>> buscarPorTitulo(@RequestParam String texto) {
        String termo = texto == null ? "" : texto.trim().toLowerCase();
        List<Chamado> resultado = chamados.stream()
                .filter(c -> c.getTitulo() != null && c.getTitulo().toLowerCase().contains(termo))
                .collect(Collectors.toList());
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/criticos")
    public ResponseEntity<List<Chamado>> listarCriticos() {
        List<Chamado> criticos = chamados.stream()
                .filter(c -> c.getPrioridade() == Prioridade.ALTA && c.getStatus() != Status.RESOLVIDO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(criticos);
    }

    @GetMapping("/resumo")
    public ResponseEntity<ResumoChamados> obterResumo() {
        long abertos = chamados.stream()
                .filter(c -> c.getStatus() == Status.ABERTO)
                .count();
        long emAndamento = chamados.stream()
                .filter(c -> c.getStatus() == Status.EM_ANDAMENTO)
                .count();
        long resolvidos = chamados.stream()
                .filter(c -> c.getStatus() == Status.RESOLVIDO)
                .count();
        long total = chamados.size();

        ResumoChamados resumo = new ResumoChamados(abertos, emAndamento, resolvidos, total);
        return ResponseEntity.ok(resumo);
    }

    @PostMapping
    public ResponseEntity<Chamado> cadastrarChamado(@RequestBody Chamado novoChamado) {
        novoChamado.setId(geradorId.incrementAndGet());

        if (novoChamado.getStatus() == null) {
            novoChamado.setStatus(Status.ABERTO);
        }
        if (novoChamado.getPrioridade() == null) {
            novoChamado.setPrioridade(Prioridade.BAIXA);
        }

        chamados.add(novoChamado);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoChamado);
    }
}
