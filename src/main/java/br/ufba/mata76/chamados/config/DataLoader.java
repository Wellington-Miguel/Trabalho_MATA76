package br.ufba.mata76.chamados.config;

import br.ufba.mata76.chamados.model.Chamado;
import br.ufba.mata76.chamados.model.Prioridade;
import br.ufba.mata76.chamados.model.Status;
import br.ufba.mata76.chamados.repository.ChamadoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    private final ChamadoRepository chamadoRepository;

    public DataLoader(ChamadoRepository chamadoRepository) {
        this.chamadoRepository = chamadoRepository;
    }

    @Override
    public void run(String... args) {
        if (chamadoRepository.count() == 0) {
            List<Chamado> chamadosIniciais = List.of(
                    new Chamado(
                            "Impressora laser do setor não imprime",
                            "Ana Paula Souza",
                            "Financeiro",
                            Prioridade.ALTA,
                            Status.ABERTO),
                    new Chamado(
                            "Computador apresentando tela azul ao iniciar",
                            "Carlos Eduardo Lima",
                            "Financeiro",
                            Prioridade.ALTA,
                            Status.EM_ANDAMENTO),
                    new Chamado(
                            "Solicitação de acesso ao sistema de folha de pagamento",
                            "Mariana Costa",
                            "RH",
                            Prioridade.MEDIA,
                            Status.ABERTO),
                    new Chamado(
                            "Troca de toner da impressora multifuncional",
                            "Roberto Alves",
                            "RH",
                            Prioridade.BAIXA,
                            Status.RESOLVIDO),
                    new Chamado(
                            "Queda intermitente na conexão Wi-Fi da sala de reuniões",
                            "Fernanda Rocha",
                            "Comercial",
                            Prioridade.ALTA,
                            Status.ABERTO),
                    new Chamado(
                            "Instalação do pacote Office no novo notebook",
                            "Lucas Mendes",
                            "Comercial",
                            Prioridade.BAIXA,
                            Status.EM_ANDAMENTO),
                    new Chamado(
                            "Redefinição de senha de conta de e-mail corporativo",
                            "Patrícia Gomes",
                            "Jurídico",
                            Prioridade.MEDIA,
                            Status.RESOLVIDO),
                    new Chamado(
                            "Servidor de arquivos indisponível na rede interna",
                            "Ricardo Oliveira",
                            "TI",
                            Prioridade.ALTA,
                            Status.RESOLVIDO),
                    new Chamado(
                            "Leitor de código de barras sem comunicação USB",
                            "Marcos Vinícius",
                            "Logística",
                            Prioridade.MEDIA,
                            Status.EM_ANDAMENTO),
                    new Chamado(
                            "Configuração de VPN para trabalho remoto",
                            "Juliana Martins",
                            "Financeiro",
                            Prioridade.BAIXA,
                            Status.ABERTO)
            );

            chamadoRepository.saveAll(chamadosIniciais);
        }
    }
}
