
package academic_learning_system.repository;

import academic_learning_system.entity.Question;
import academic_learning_system.entity.Topic;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository
        extends JpaRepository<Question, Long> {

    List<Question> findByTopic(Topic topic);
}
