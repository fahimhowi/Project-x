extends Node3D

func _ready():
    create_world()

func create_world():
    var environment = WorldEnvironment.new()
    var env = Environment.new()
    env.background_mode = Environment.BG_SKY
    env.sky = Sky.new()
    environment.environment = env
    add_child(environment)

    var sun = DirectionalLight3D.new()
    sun.rotation_degrees = Vector3(-45, -30, 0)
    sun.shadow_enabled = true
    add_child(sun)

    create_ground()
    create_buildings()

func create_ground():
    var ground = StaticBody3D.new()
    ground.name = "Ground"

    var mesh = MeshInstance3D.new()
    var shape_mesh = BoxMesh.new()
    shape_mesh.size = Vector3(200, 1, 200)
    mesh.mesh = shape_mesh

    var mat = StandardMaterial3D.new()
    mat.albedo_color = Color(0.22, 0.38, 0.20)
    mesh.material_override = mat
    ground.add_child(mesh)

    var collision = CollisionShape3D.new()
    var box = BoxShape3D.new()
    box.size = Vector3(200, 1, 200)
    collision.shape = box
    ground.add_child(collision)

    add_child(ground)

func create_buildings():
    for i in range(8):
        var building = MeshInstance3D.new()
        var mesh = BoxMesh.new()
        mesh.size = Vector3(12, 20 + i * 2, 12)
        building.mesh = mesh
        building.position = Vector3(
            (i % 4) * 25 - 38,
            10 + i,
            -30 - (i / 4) * 30
        )

        var mat = StandardMaterial3D.new()
        mat.albedo_color = Color(0.45 + i * 0.03, 0.48, 0.55)
        building.material_override = mat

        add_child(building)
