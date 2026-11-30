USE FlowControl;
ALTER TABLE Product ADD COLUMN IF NOT EXISTS MinimumStock INT NOT NULL DEFAULT 0;

CREATE TABLE IF NOT EXISTS EntradaInventario (
    Id INT PRIMARY KEY AUTO_INCREMENT,
    Product_Id INT NOT NULL,
    User_Id INT NOT NULL,
    Fecha DATETIME NOT NULL,
    Cantidad INT NOT NULL,
    Motivo VARCHAR(200) NOT NULL,
    FOREIGN KEY (Product_Id) REFERENCES Product(Id),
    FOREIGN KEY (User_Id) REFERENCES `User`(Id),
    INDEX (Product_Id, Fecha, Id)
) ENGINE=InnoDB;
