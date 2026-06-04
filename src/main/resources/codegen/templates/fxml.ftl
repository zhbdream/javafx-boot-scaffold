<?xml version="1.0" encoding="UTF-8"?>

<?import javafx.geometry.Insets?>
<?import javafx.scene.control.*?>
<?import javafx.scene.layout.*?>

<BorderPane prefHeight="768.0" prefWidth="1024.0" styleClass="manage-root" xmlns="http://javafx.com/javafx/8.0.172-ea" xmlns:fx="http://javafx.com/fxml/1" fx:controller="${basePackage}.ctrl.${className}ManageCtrl">
   <top>
      <VBox spacing="0.0">
         <padding>
            <Insets bottom="12.0" left="20.0" right="20.0" top="20.0" />
         </padding>
         <children>
            <Label styleClass="breadcrumb" text="代码生成 / ${moduleName}" />
            <VBox spacing="14.0" styleClass="manage-toolbar">
               <children>
                  <VBox spacing="4.0">
                     <children>
                        <Label styleClass="manage-title" text="${moduleName}" />
                        <Label styleClass="manage-subtitle" text="表 ${tableName} · 由代码生成器创建" />
                     </children>
                  </VBox>
                  <HBox alignment="CENTER_LEFT" spacing="10.0">
                     <children>
                        <TextField fx:id="txtKeyword" promptText="🔍 关键字搜索" prefWidth="240.0" styleClass="form-control" />
                        <Button mnemonicParsing="false" onAction="#onSearch" text="搜索" styleClass="btn btn-primary" />
                        <Button mnemonicParsing="false" onAction="#onRefresh" text="刷新" styleClass="btn btn-info" />
                        <Button mnemonicParsing="false" onAction="#onAdd" text="＋ 新增" styleClass="btn btn-success" />
                        <Button mnemonicParsing="false" onAction="#onEdit" text="编辑" styleClass="btn btn-warning" />
                        <Button mnemonicParsing="false" onAction="#onDelete" text="删除" styleClass="btn btn-default" />
                        <Region HBox.hgrow="ALWAYS" />
                        <Button mnemonicParsing="false" onAction="#onBack" text="← 返回主页" styleClass="btn btn-default" />
                     </children>
                  </HBox>
               </children>
            </VBox>
         </children>
      </VBox>
   </top>
   <center>
      <VBox styleClass="manage-table-wrap">
         <children>
            <TableView fx:id="tblData" VBox.vgrow="ALWAYS">
               <columns>
<#list table.listColumns as col>
                  <TableColumn fx:id="${col.columnVarName}" prefWidth="120.0" text="${col.label}" />
</#list>
               </columns>
            </TableView>
         </children>
      </VBox>
   </center>
</BorderPane>
