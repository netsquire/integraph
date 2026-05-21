package kg.model

import upickle.default.macroRW
import upickle.legacy.ReadWriter

// Type flow:
// 1. LLM generates StructuredOutput (context + graph as list of maps)
// 2. StructuredOutput is converted to StructuredOutputDTO (with Context, Concept, LinkDTO)
// 3. StructuredOutputDTO is converted to KnowledgeGraph (with Node and Link)
// 4. KnowledgeGraph is converted to KGUI object for visualization, reasoning, etc.

class Label(id: Int, name: String, desc: Option[String]) {
  def this() = this(0, "_label_", None) // Default constructor for Jackson
  def this(id: Int, name: String) = this(id, name, None)
}

class Tag(id: Int, name: String, desc: Option[String]) {
  def this() = this(0, "_label_", None) // Default constructor for Jackson
  def this(id: Int, name: String) = this(id, name, None)
}

case class Node(id: Int, name: String, labels: Option[List[Label]], links: Option[List[Link]], tags: Option[List[Tag]]) {
  def this() = this(0, "_node_", None, None, None) // Default constructor for Jackson
  def this(id: Int, name: String) = this(id, name, None, None, None)
}
//object Node { implicit val rw: ReadWriter[Node] = macroRW }

case class Link(subjectId: Int, objectId: Int, relation: Label, weight: Option[Double], labels: Option[List[Label]], tags: Option[List[Tag]]) {
  def this() = this(0, 0, new Label(0, "_link_"), None, None, None)
  def this(subjectId: Int, objectId: Int, relation: Label) = this(subjectId, objectId, relation, None, None, None)
}
case class Relation(subjectId: Node, objectId: Node, edge: Label, weight: Option[Double], labels: Option[List[Label]], tags: Option[List[Tag]])
//object Link { implicit val rw: ReadWriter[Link] = macroRW }

case class Graph(var name: Option[String],
            var rootNode: Option[Node],
            var contexts: Option[List[Context]],
            var links: List[Link],
            var nodes: List[Node]) {
  def this() = this(None, None, None, Nil, Nil) // Default constructor for Jackson
  def setName(name: String): Unit = this.name = Some(name)
  def setRoot(root: Node): Unit = this.rootNode = Some(root)
  def setLinks(links: List[Link]): Unit = this.links = links
  def setNodes(nodes: List[Node]): Unit = this.nodes = nodes
  def setContexts(contexts: List[Context]): Unit = this.contexts = Some(contexts)
}

// Schema Mapping:
//            contexts: [id, name]
//            concepts: [concept_id, label, context_id]
//            links: [source_id, relation, target_id, weight]

//@JsonFormat(shape = JsonFormat.Shape.ARRAY)
//@JsonPropertyOrder(Array("id", "name"))
case class Context(id: Int, name: String)

//@JsonFormat(shape = JsonFormat.Shape.ARRAY)
//@JsonPropertyOrder(Array("id", "notion", "contextId"))
case class Concept(id: Int, notion: String, contextId: Int)

//@JsonFormat(shape = JsonFormat.Shape.ARRAY)
//@JsonPropertyOrder(Array("sourceId", "relation", "targetId", "weight"))
case class LinkDTO(sourceId: Int, relation: String, targetId: Int, weight: Option[Double])

//@JsonFormat(shape = JsonFormat.Shape.ARRAY)
//@JsonPropertyOrder(Array("contexts", "concepts", "links"))
case class StructuredOutputDTO(contexts: List[Context], concepts: List[Concept], links: List[LinkDTO])


/** ******** JSON structure for a structured output **********
 * {
 * "context": "string",
 * "graph": [{"concept1":"link1"}, {"concept2":"link2"}, ...],
 * }
 * DTO for structured output from LLMs
 */

case class StructuredOutput(
                             //@JsonProperty("context")
                             val context: String,
                             //@JsonProperty("graph")
                             val graph: List[Map[String, String]]
                           )