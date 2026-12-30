package bmock_companion.repository;

import bmock_companion.model.AttemptAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttemptAnswerRepository extends JpaRepository<AttemptAnswer, Long> {

    List<AttemptAnswer> findByProgress_Id(Long progressId);

    List<AttemptAnswer> findByProgress_User_Id(Long userId);
}
