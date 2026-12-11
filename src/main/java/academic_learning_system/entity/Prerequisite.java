
package academic_learning_system.entity;

import jakarta.persistence.*;

@Entity
@Table(
    name = "prerequisites",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"topic_id", "prerequisite_topic_id"}
        )
    }
)
public class Prerequisite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Topic that requires another topic
    @ManyToOne
    @JoinColumn(name = "topic_id", nullable = false)
    private Topic topic;

    // Foundational topic that should be learned first
    @ManyToOne
    @JoinColumn(name = "prerequisite_topic_id", nullable = false)
    private Topic prerequisiteTopic;

    public Prerequisite() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Topic getTopic() {
        return topic;
    }

    public void setTopic(Topic topic) {
        this.topic = topic;
    }

    public Topic getPrerequisiteTopic() {
        return prerequisiteTopic;
    }

    public void setPrerequisiteTopic(Topic prerequisiteTopic) {
        this.prerequisiteTopic = prerequisiteTopic;
    }
}
