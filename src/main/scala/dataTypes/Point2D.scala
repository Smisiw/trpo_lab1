package dataTypes

case class Point2D(var x: Double, var y: Double) extends Serializable {
  def distance: Double = math.sqrt(x * x + y * y)
  override def toString: String = s"($x, $y)"
}
