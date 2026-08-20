package kg.model

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto._

// Type flow:
// 1. LLM generates StructuredOutput (context + graph as list of maps)
// 2. StructuredOutput is converted to StructuredOutputDTO (with Context, Concept, LinkDTO)
// 3. StructuredOutputDTO is converted to KnowledgeGraph (with Node and Link)
// 4. KnowledgeGraph is converted to KGUI object for visualization, reasoning, etc.

final case class Label(id: Int, name: String, desc: Option[String])
object Label {
  implicit val decoder: Decoder[Label] = deriveDecoder[Label]
  implicit val encoder: Encoder[Label] = deriveEncoder[Label]
}

sealed trait Pointable:
  def id: Int
  def label: Label

  given Decoder[Pointable] = deriveDecoder
  given Encoder[Pointable] = deriveEncoder

//  object Pointable {
//    implicit val decoder: Decoder[Pointable] = deriveDecoder[Pointable]
//    implicit val encoder: Encoder[Pointable] = deriveEncoder[Pointable]
//  }

case class Node(id: Int, label: Label) extends Pointable
object Node {
  implicit val decoder: Decoder[Node] = deriveDecoder[Node]
  implicit val encoder: Encoder[Node] = deriveEncoder[Node]

  // Option B: Scala 3 syntax
  // given Decoder[Graph] = deriveDecoder
  // given Encoder[Graph] = deriveEncoder
}

case class VisibleNode(id: Int, label: Label, displayName: String, color: String, size: Int, desc: String) extends Pointable
object VisibleNode {
  implicit val decoder: Decoder[VisibleNode] = deriveDecoder[VisibleNode]
  implicit val encoder: Encoder[VisibleNode] = deriveEncoder[VisibleNode]
}

sealed trait Linkable:
  def subj: Pointable
  def predicate: Label
  def obj: Pointable

case class Link(subj: Pointable, predicate: Label, obj: Pointable,
                weight: Option[Double], labels: Option[List[Label]]
               ) extends Linkable
object Link {
  implicit val decoder: Decoder[Link] = deriveDecoder[Link]
  implicit val encoder: Encoder[Link] = deriveEncoder[Link]
}

case class VisibleLink(subj: Pointable, predicate: Label, obj: Pointable,
                       weight: Option[Double], labels: Option[List[Label]],
                       size: Int, color: String
               ) extends Linkable
object VisibleLink {
  implicit val decoder: Decoder[VisibleLink] = deriveDecoder[VisibleLink]
  implicit val encoder: Encoder[VisibleLink] = deriveEncoder[VisibleLink]
}

case class Concept(
                    id: Int,
                    label: Label,
                    desc: Option[String] = None
                  )

sealed trait Meaningful

case class Graph(
                  links: List[Link],
                  nodes: List[Node]
                ) extends Meaningful
object Graph {
  implicit val decoder: Decoder[Graph] = deriveDecoder[Graph]
  implicit val encoder: Encoder[Graph] = deriveEncoder[Graph]
}

object Pointable {
  implicit val decoder: Decoder[Pointable] = deriveDecoder[Pointable]
  implicit val encoder: Encoder[Pointable] = deriveEncoder[Pointable]

}

case class VisibleGraph(
                        nodes: List[VisibleNode],
                        links: List[VisibleLink],
                        displayName: String,
                        nodeColor: String,
                        linkColor: String,
                        desc: String
                        ) extends Meaningful
object VisibleGraph {
  implicit val decoder: Decoder[VisibleGraph] = deriveDecoder[VisibleGraph]
  implicit val encoder: Encoder[VisibleGraph] = deriveEncoder[VisibleGraph]
}

case class StructuredOutput(context: String, graph: List[Map[String, String]])