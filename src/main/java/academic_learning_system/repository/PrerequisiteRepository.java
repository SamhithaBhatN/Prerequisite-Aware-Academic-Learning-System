
package academic_learning_system.repository;

import academic_learning_system.entity.Prerequisite;
import academic_learning_system.entity.Topic;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrerequisiteRepository
        extends JpaRepository<Prerequisite, Long> {

    List<Prerequisite> findByTopic(Topic topic);

    boolean existsByTopicAndPrerequisiteTopic(
            Topic topic,
            Topic prerequisiteTopic
    );
}
