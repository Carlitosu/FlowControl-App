USE FlowControl;
START TRANSACTION;

INSERT INTO Product (Name, Category, Price, Stock, MinimumStock, Description, ImageUrl, Active)
SELECT c.Nombre, c.Categoria, c.Precio, c.Stock, c.Minimo, c.Descripcion, c.Foto, 1
FROM (
    SELECT 'Aurora Rosa' AS Nombre, 'Ramos' AS Categoria, 650.00 AS Precio, 12 AS Stock, 3 AS Minimo,
           'Rosas de jardín rosadas, lisianthus blanco y ramas de eucalipto, envueltos en papel crema.' AS Descripcion,
           'media/catalogo/aurora-rosa.png' AS Foto
    UNION ALL SELECT 'Sol Dorado', 'Ramos', 520.00, 10, 3,
           'Ramo de girasoles amarillos con manzanilla y follaje fresco, envuelto en papel kraft.',
           'media/catalogo/sol-dorado.png'
    UNION ALL SELECT 'Amor en Rosas', 'Románticos', 790.00, 8, 2,
           'Doce rosas rojas con nube blanca, papel marfil y un lazo color vino.',
           'media/catalogo/amor-en-rosas.png'
    UNION ALL SELECT 'Brisa Lila', 'Arreglos en florero', 720.00, 6, 2,
           'Crisantemos lavanda, lisianthus lila y rosas blancas en un florero de cerámica.',
           'media/catalogo/brisa-lila.png'
    UNION ALL SELECT 'Jardín de Luz', 'Ramos', 690.00, 9, 2,
           'Lirios blancos, rosas marfil y eucalipto con envoltura verde salvia.',
           'media/catalogo/jardin-de-luz.png'
) AS c
WHERE NOT EXISTS (SELECT 1 FROM Product p WHERE p.Name = c.Nombre OR p.ImageUrl = c.Foto);

COMMIT;
