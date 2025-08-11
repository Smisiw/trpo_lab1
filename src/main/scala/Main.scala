import gui.GuiController
import scalafx.application.JFXApp3
import scalafx.geometry.Insets
import scalafx.scene.Scene
import scalafx.scene.control.{Button, Label, TextField}
import scalafx.scene.layout.VBox

object Main extends JFXApp3{
  override def start(): Unit = {
    stage = new JFXApp3.PrimaryStage {
      title = "DoubleLinkedList GUI"
      width = 600
      height = 400
      scene = new Scene {
        root = new GuiController().rootPane
      }
    }
  }
}
