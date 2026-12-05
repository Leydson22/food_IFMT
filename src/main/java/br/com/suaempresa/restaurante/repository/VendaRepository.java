package br.com.suaempresa.restaurante.repository;

import br.com.suaempresa.restaurante.model.Status;
import br.com.suaempresa.restaurante.model.Venda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface VendaRepository extends JpaRepository<Venda, Long> {
    List<Venda> findByStatus(Status status);
    long countByStatus(Status status);

    @Query("SELECT SUM(v.valorTotal) FROM Venda v WHERE v.status = :status")
    Double somarValorPorStatus(@Param("status") Status status);
}
