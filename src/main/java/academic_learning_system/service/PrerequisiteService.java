
package academic_learning_system.service;

import academic_learning_system.entity.Prerequisite;
import academic_learning_system.entity.Topic;
import academic_learning_system.repository.PrerequisiteRepository;
import academic_learning_system.repository.TopicRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PrerequisiteService {

    private final PrerequisiteRepository prerequisiteRepository;
    private final TopicRepository topicRepository;

    public PrerequisiteService(
            PrerequisiteRepository prerequisiteRepository,
            TopicRepository topicRepository) {

        this.prerequisiteRepository = prerequisiteRepository;
        this.topicRepository = topicRepository;
    }

    // Add a prerequisite relationship
    public Prerequisite addPrerequisite(
            Long topicId,
            Long prerequisiteTopicId) {

        Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Topic not found.")
                );

        Topic prerequisiteTopic =
                topicRepository.findById(prerequisiteTopicId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Prerequisite topic not found."
                        )
                );

        if (topicId.equals(prerequisiteTopicId)) {
            throw new IllegalArgumentException(
                    "A topic cannot be its own prerequisite."
            );
        }

        if (prerequisiteRepository
                .existsByTopicAndPrerequisiteTopic(
                        topic, prerequisiteTopic)) {

            throw new IllegalArgumentException(
                    "This prerequisite relationship already exists."
            );
        }

        Prerequisite prerequisite = new Prerequisite();
        prerequisite.setTopic(topic);
        prerequisite.setPrerequisiteTopic(prerequisiteTopic);

        return prerequisiteRepository.save(prerequisite);
    }

    // Get all prerequisite relationships
    public List<Prerequisite> getAllPrerequisites() {
        return prerequisiteRepository.findAll();
    }

    // Delete a prerequisite relationship
    public void deletePrerequisite(Long id) {

        Prerequisite prerequisite =
                prerequisiteRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Prerequisite relationship not found."
                        )
                );

        prerequisiteRepository.delete(prerequisite);
    }
}
