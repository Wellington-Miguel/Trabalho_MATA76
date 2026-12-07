package br.ufba.mata76.chamados.service;

import br.ufba.mata76.chamados.dto.ChamadoRequestDTO;
import br.ufba.mata76.chamados.dto.ChamadoResponseDTO;
import br.ufba.mata76.chamados.dto.ResumoChamadosDTO;
import br.ufba.mata76.chamados.model.Chamado;
import br.ufba.mata76.chamados.model.Prioridade;
import br.ufba.mata76.chamados.model.Status;
import br.ufba.mata76.chamados.repository.ChamadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ChamadoService {

    private final ChamadoRepository chamadoRepository;

    public ChamadoService(ChamadoRepository chamadoRepository) {
        this.chamadoRepository = chamadoRepository;
    }

    @Transactional(readOnly = true)
    public List<ChamadoResponseDTO> listarTodos() {
        return chamadoRepository.findAllByOrderByIdAsc()
                .stream()
                .map(ChamadoResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<ChamadoResponseDTO> buscarPorId(Long id) {
        return chamadoRepository.findById(id)
                .map(ChamadoResponseDTO::fromEntity);
    }

    @Transactional(readOnly = true)
    public List<ChamadoResponseDTO> filtrarPorSetor(String nome) {
        String termo = nome == null ? "" : nome.trim();
        if (termo.isEmpty()) {
            return Collections.emptyList();
        }
        return chamadoRepository.findBySetorIgnoreCaseOrderByIdAsc(termo)
                .stream()
                .map(ChamadoResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ChamadoResponseDTO> filtrarPorPrioridade(String nivel) {
        if (nivel == null || nivel.trim().isEmpty()) {
            return Collections.emptyList();
        }
        Prioridade prioridade;
        try {
            prioridade = Prioridade.fromString(nivel);
        } catch (IllegalArgumentException e) {
            return Collections.emptyList();
        }
        return chamadoRepository.findByPrioridadeOrderByIdAsc(prioridade)
                .stream()
                .map(ChamadoResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ChamadoResponseDTO> buscarPorTitulo(String texto) {
        String termo = texto == null ? "" : texto.trim();
        return chamadoRepository.findByTituloContainingIgnoreCaseOrderByIdAsc(termo)
                .stream()
                .map(ChamadoResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ChamadoResponseDTO> listarCriticos() {
        return chamadoRepository.findByPrioridadeAndStatusNotOrderByIdAsc(Prioridade.ALTA, Status.RESOLVIDO)
                .stream()
                .map(ChamadoResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ResumoChamadosDTO obterResumo() {
        long abertos = chamadoRepository.countByStatus(Status.ABERTO);
        long emAndamento = chamadoRepository.countByStatus(Status.EM_ANDAMENTO);
        long resolvidos = chamadoRepository.countByStatus(Status.RESOLVIDO);
        long total = chamadoRepository.count();

        return new ResumoChamadosDTO(abertos, emAndamento, resolvidos, total);
    }

    @Transactional
    public ChamadoResponseDTO cadastrar(ChamadoRequestDTO request) {
        Prioridade prioridade = request.getPrioridade() != null ? request.getPrioridade() : Prioridade.BAIXA;
        Status status = request.getStatus() != null ? request.getStatus() : Status.ABERTO;

        Chamado novoChamado = new Chamado(
                request.getTitulo(),
                request.getSolicitante(),
                request.getSetor(),
                prioridade,
                status
        );

        Chamado salvo = chamadoRepository.save(novoChamado);
        return ChamadoResponseDTO.fromEntity(salvo);
    }

    @Transactional
    public Optional<ChamadoResponseDTO> atualizar(Long id, ChamadoRequestDTO request) {
        return chamadoRepository.findById(id)
                .map(chamadoExistente -> {
                    chamadoExistente.setTitulo(request.getTitulo());
                    chamadoExistente.setSolicitante(request.getSolicitante());
                    chamadoExistente.setSetor(request.getSetor());
                    if (request.getPrioridade() != null) {
                        chamadoExistente.setPrioridade(request.getPrioridade());
                    }
                    if (request.getStatus() != null) {
                        chamadoExistente.setStatus(request.getStatus());
                    }
                    Chamado atualizado = chamadoRepository.save(chamadoExistente);
                    return ChamadoResponseDTO.fromEntity(atualizado);
                });
    }

    @Transactional
    public boolean excluir(Long id) {
        if (!chamadoRepository.existsById(id)) {
            return false;
        }
        chamadoRepository.deleteById(id);
        return true;
    }
}
