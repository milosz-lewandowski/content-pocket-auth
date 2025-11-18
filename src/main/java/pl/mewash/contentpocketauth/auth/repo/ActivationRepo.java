package pl.mewash.contentpocketauth.auth.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.mewash.contentpocketauth.auth.model.Activation;
import pl.mewash.contentpocketauth.auth.model.TemporaryActivation;

import java.util.List;
import java.util.Optional;

public interface ActivationRepo extends JpaRepository<Activation, String> {

    Optional<Activation> findByCodeIgnoreCase(String code);

    @Query("select a from Activation a where TYPE(a) = :type and a.status = :status")
    List<? extends Activation> findByTypeAndStatus(@Param("type") Class<? extends Activation> type,
                                                   @Param("status") Activation.Status status);

    @Query("select t from TemporaryActivation t where t.period = :period and t.status = :status")
    List<TemporaryActivation> findTemporaryByPeriodAndStatus(@Param("period") TemporaryActivation.Period period,
                                                             @Param("status") Activation.Status status);

    boolean existsByCodeIgnoreCase(String code);
}