-- =======================================
-- SEED DATA: SERVICE_GENERAL (categorías principales)
-- =======================================
TRUNCATE TABLE service_subcategory RESTART IDENTITY CASCADE;
TRUNCATE TABLE service_general RESTART IDENTITY CASCADE;


INSERT INTO service_general (name, description) VALUES
                                                    ('Hogar y Mantenimiento', 'Servicios destinados a arreglos, limpieza o mantenimiento general de viviendas.'),
                                                    ('Cuidado Personal y del Hogar', 'Orientado a servicios humanos o de asistencia.'),
                                                    ('Tecnología y Electrónica', 'Para soporte técnico, instalación o reparación de dispositivos.'),
                                                    ('Vehículos y Transporte', 'Relacionados con movilidad y mantenimiento vehicular.'),
                                                    ('Servicios Profesionales', 'Servicios especializados o técnicos no manuales.'),
                                                    ('Eventos y Otros Servicios', 'Para ocasiones puntuales o personalizados.');

-- =======================================
-- SEED DATA: SERVICE_SUBCATEGORY (subcategorías por categoría)
-- =======================================

-- Hogar y Mantenimiento (1)
INSERT INTO service_subcategory (name, description, general_service_id) VALUES
                                                                            ('Plomería', 'Instalaciones y reparaciones de cañerías, griferías y sanitarios.', 1),
                                                                            ('Electricidad', 'Instalación, reparación y mantenimiento de sistemas eléctricos.', 1),
                                                                            ('Albañilería', 'Construcción, reparaciones y remodelaciones en viviendas.', 1),
                                                                            ('Pintura', 'Aplicación de pintura en interiores, exteriores y restauración.', 1),
                                                                            ('Limpieza general o por hora', 'Limpieza de casas, oficinas o locales comerciales.', 1),
                                                                            ('Jardinería y poda', 'Mantenimiento de jardines, corte de césped y poda de árboles.', 1),
                                                                            ('Fumigación', 'Control de plagas en hogares o empresas.', 1),
                                                                            ('Gasista / Calefacción', 'Instalación y reparación de gas y calefacción.', 1),
                                                                            ('Carpintería', 'Fabricación, reparación o instalación de muebles de madera.', 1);

-- Cuidado Personal y del Hogar (2)
INSERT INTO service_subcategory (name, description, general_service_id) VALUES
                                                                            ('Cuidado de adultos mayores', 'Asistencia y acompañamiento a personas mayores.', 2),
                                                                            ('Niñeras / Babysitters', 'Cuidado de niños en el hogar.', 2),
                                                                            ('Asistencia doméstica', 'Tareas de limpieza, cocina y organización en el hogar.', 2),
                                                                            ('Enfermería domiciliaria', 'Atención de enfermería en domicilio.', 2),
                                                                            ('Acompañamiento terapéutico', 'Soporte emocional y acompañamiento psicológico.', 2);

-- Tecnología y Electrónica (3)
INSERT INTO service_subcategory (name, description, general_service_id) VALUES
                                                                            ('Reparación de celulares y computadoras', 'Servicio técnico y mantenimiento de dispositivos electrónicos.', 3),
                                                                            ('Instalación de cámaras / domótica', 'Configuración de sistemas de seguridad y automatización del hogar.', 3),
                                                                            ('Mantenimiento de redes Wi-Fi', 'Optimización e instalación de redes inalámbricas.', 3),
                                                                            ('Configuración de dispositivos inteligentes', 'Instalación de equipos smart home y soporte técnico.', 3);

-- Vehículos y Transporte (4)
INSERT INTO service_subcategory (name, description, general_service_id) VALUES
                                                                            ('Mecánica automotriz', 'Reparación y mantenimiento de vehículos.', 4),
                                                                            ('Lavado de autos a domicilio', 'Servicio de lavado y detallado vehicular.', 4),
                                                                            ('Electricista automotor', 'Reparaciones eléctricas de automóviles y motos.', 4),
                                                                            ('Transporte o fletes', 'Traslado de cargas, mudanzas o repartos.', 4),
                                                                            ('Moto mensajería', 'Envío rápido de documentos o paquetes.', 4);

-- Servicios Profesionales (5)
INSERT INTO service_subcategory (name, description, general_service_id) VALUES
                                                                            ('Contadores / Gestores', 'Asesoramiento contable y trámites administrativos.', 5),
                                                                            ('Abogados', 'Servicios legales y representación jurídica.', 5),
                                                                            ('Diseñadores gráficos / Web', 'Diseño visual, branding y desarrollo web.', 5),
                                                                            ('Programadores / Soporte IT', 'Desarrollo de software, sitios web y soporte técnico.', 5),
                                                                            ('Community Managers', 'Gestión de redes sociales y marketing digital.', 5);

-- Eventos y Otros Servicios (6)
INSERT INTO service_subcategory (name, description, general_service_id) VALUES
                                                                            ('Fotografía / Filmación', 'Cobertura visual para eventos o proyectos personales.', 6),
                                                                            ('Maquillaje / Peluquería', 'Servicios de belleza y estilismo.', 6),
                                                                            ('Organización de eventos', 'Planificación y coordinación de eventos sociales o corporativos.', 6),
                                                                            ('Catering / Pastelería', 'Preparación y servicio de alimentos para eventos.', 6),
                                                                            ('DJ / Sonido / Luces', 'Ambientación musical e iluminación para fiestas.', 6);
