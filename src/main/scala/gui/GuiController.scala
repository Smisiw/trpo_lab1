package gui

import dataTypes.*
import exceptions.WrongDataInputFormat
import scalafx.geometry.Insets
import scalafx.scene.control.Alert.AlertType
import scalafx.scene.control.{Alert, Button, ButtonType, ComboBox, Label, TextArea, TextField}
import scalafx.scene.layout.{HBox, VBox}
import structures.DoubleLinkedList
import traits.UserType

class GuiController {
  private val factory = new FactoryType()
  private var currentType: UserType = factory.getBuilderByName("String")
  private var list = new DoubleLinkedList(currentType)

  private val dataTypeSelector = new ComboBox[String](factory.getTypeNameList) {
    value = "String"
    onAction = _ => {
      val selected = value.value
      currentType = factory.getBuilderByName(selected)
      list = new DoubleLinkedList(currentType)
      updateOutput()
    }
  }

  private val inputField = new TextField {
    promptText = "Введите значение"
    prefWidth = 100
  }

  private val insertIndexField = new TextField {
    promptText = "Индекс для вставки"
    prefWidth = 50
  }

  private val insertValueField = new TextField {
    promptText = "Значение для вставки"
    prefWidth = 100
  }

  private val deleteIndexField = new TextField {
    promptText = "Индекс для удаления"
    prefWidth = 50
  }

  private val getIndexField = new TextField {
    promptText = "Индекс для получения"
    prefWidth = 50
  }

  private val outputArea = new TextArea {
    editable = false
    prefRowCount = 15
  }

  private def updateOutput(): Unit = {
    val builder = new StringBuilder()
    list.forEach(obj => builder.append(Option(obj).getOrElse("null").toString + "\n"))
    println(list.toString())
    outputArea.text = builder.toString()
  }

  private def showError(errorTitle: String, message: String): Unit = {
    new Alert(AlertType.Error) {
      initOwner(null)
      title = "Ошибка"
      headerText = errorTitle
      contentText = message
      buttonTypes = Seq(ButtonType.OK)
    }.showAndWait()
  }

  val rootPane: VBox = new VBox {
    spacing = 10
    padding = Insets(10)
    children = Seq(
      new HBox {
        spacing = 10
        children = Seq(new Label("Тип данных:"), dataTypeSelector)
      },
      new HBox() {
        spacing = 10
        children = Seq(
          new VBox() {
            spacing = 10
            children = Seq(inputField,
              new Button("Добавить") {
                prefWidth = 100
                onAction = _ => {
                  try {
                    val value = currentType.parseValue(inputField.text.value)
                    list.add(value)
                    updateOutput()
                  } catch
                    case e: WrongDataInputFormat =>
                      showError("Неверный формат ввода", e.getMessage)
                }
              },
              new Button("Сортировать") {
                prefWidth = 100
                onAction = _ => {
                  list.sort()
                  updateOutput()
                }
              },
              new Button("Очистить") {
                prefWidth = 100
                onAction = _ => {
                  list = new DoubleLinkedList(currentType)
                  updateOutput()
                }
              }
            )
          },
          new VBox() {
            spacing = 10
            children = Seq(
              insertIndexField, insertValueField,
              new Button("Вставить") {
                prefWidth = 100
                onAction = _ => {
                  try {
                    val index = insertIndexField.text.value.toInt
                    val value = currentType.parseValue(insertValueField.text.value)
                    list.add(index, value)
                    updateOutput()
                  } catch
                    case e: Exception => showError("Ошибка вставки", e.getMessage)
                }
              }
            )
          },
          new VBox() {
            spacing = 10
            children = Seq(
              deleteIndexField,
              new Button("Удалить") {
                prefWidth = 100
                onAction = _ => {
                  try {
                    val index = deleteIndexField.text.value.toInt
                    list.remove(index)
                    updateOutput()
                  } catch
                    case e: Exception => showError("Ошибка удаления", e.getMessage)
                }
              }
            )
          },
          new VBox() {
            spacing = 10
            children = Seq(
              getIndexField,
              new Button("Получить") {
                prefWidth = 100
                onAction = _ => {
                  try {
                    val index = getIndexField.text.value.toInt
                    val value = Option(list.get(index)).getOrElse("null").toString
                    new Alert(Alert.AlertType.Information) {
                      title = "Результат"
                      headerText = s"Элемент по индексу $index"
                      contentText = value
                    }.showAndWait()
                  } catch
                    case e: Exception => showError("Ошибка получения", e.getMessage)
                }
              }
            )
          },
          new VBox() {
            spacing = 10
            children = Seq(
              new Button("Сохранить") {
                prefWidth = 100
                onAction = _ => {
                  try {
                    list.save("list.ser")
                    new Alert(Alert.AlertType.Information) {
                      title = "Успех"
                      headerText = "Список сохранён"
                    }.showAndWait()
                  } catch
                    case e: Exception => showError("Ошибка сохранения", e.getMessage)
                }
              },
              new Button("Загрузить") {
                prefWidth = 100
                onAction = _ => {
                  try {
                    val loaded = DoubleLinkedList.load("list.ser")
                    val loadedType = loaded.userType

                    currentType = loadedType
                    dataTypeSelector.value = currentType.typeName
                    list = loaded

                    updateOutput()

                    new Alert(Alert.AlertType.Information) {
                      title = "Успех"
                      headerText = s"Загружен список типа ${currentType.typeName}"
                    }.showAndWait()
                  } catch {
                    case ex: Exception => showError("Ошибка загрузки", ex.getMessage)
                  }
                }
              }
            )
          },
        )
      },
      outputArea
    )
  }
}