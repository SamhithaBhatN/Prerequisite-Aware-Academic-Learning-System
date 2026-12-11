
package academic_learning_system.repository;

import academic_learning_system.entity.QuestionOption;
import academic_learning_system.entity.Question;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionOptionRepository
        extends JpaRepository<QuestionOption, Long> {

    List<QuestionOption> findByQuestionOrderByIdAsc(Question question);

    void deleteByQuestion(Question question);
}
