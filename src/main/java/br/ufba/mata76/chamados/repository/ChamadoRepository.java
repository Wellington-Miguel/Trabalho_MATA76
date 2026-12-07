package br.ufba.mata76.chamados.repository;

import br.ufba.mata76.chamados.model.Chamado;
import br.ufba.mata76.chamados.model.Prioridade;
import br.ufba.mata76.chamados.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChamadoRepository extends JpaRepository<Chamado, Long> {

    List<Chamado> findAllByOrderByIdAsc();

    List<Chamado> findBySetorIgnoreCaseOrderByIdAsc(String setor);

    List<Chamado> findByPrioridadeOrderByIdAsc(Prioridade prioridade);

    List<Chamado> findByTituloContainingIgnoreCaseOrderByIdAsc(String texto);

    List<Chamado> findByPrioridadeAndStatusNotOrderByIdAsc(Prioridade prioridade, Status status);

    long countByStatus(Status status);
}
