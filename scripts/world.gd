extends Node3D

var ground_material: StandardMaterial3D
var road_material: StandardMaterial3D

func _ready():
    create_environment()
    create_ground()
    create_roads()
    create_city()
    create_village()
    create_trees()
    create_player()

func make_material(color: Color, roughness := 0.85):
    var mat = StandardMaterial3D.new()
    mat.albedo_color = color
    mat.roughness = roughness
    return mat

func create_environment():
    var world_env = WorldEnvironment.new()
    var env = Environment.new()

    env.background_mode = Environment.BG_SKY
    var sky = Sky.new()
    var sky_material = ProceduralSkyMaterial.new()
    sky_material.sky_top_color = Color(0.12, 0.3, 0.58)
    sky_material.sky_horizon_color = Color(0.65, 0.78, 0.9)
    sky_material.ground_bottom_color = Color(0.18, 0.2, 0.16)
    sky_material.ground_horizon_color = Color(0.55, 0.62, 0.55)
    sky.sky_material = sky_material
    env.sky = sky
    env.ambient_light_source = Environment.AMBIENT_SOURCE_SKY
    env.ambient_light_energy = 0.65
    env.tonemap_mode = Environment.TONE_MAPPER_FILMIC

    world_env.environment = env
    add_child(world_env)

    var sun = DirectionalLight3D.new()
    sun.rotation_degrees = Vector3(-48, -30, 0)
    sun.light_energy = 1.2
    sun.shadow_enabled = true
    add_child(sun)

func create_box(parent, size: Vector3, pos: Vector3, material, solid := false):
    var body = StaticBody3D.new() if solid else Node3D.new()
    body.position = pos
    parent.add_child(body)

    var mesh_instance = MeshInstance3D.new()
    var mesh = BoxMesh.new()
    mesh.size = size
    mesh_instance.mesh = mesh
    mesh_instance.material_override = material
    body.add_child(mesh_instance)

    if solid:
        var collision = CollisionShape3D.new()
        var shape = BoxShape3D.new()
        shape.size = size
        collision.shape = shape
        body.add_child(collision)

    return body

func create_ground():
    ground_material = make_material(Color(0.25, 0.38, 0.22))
    create_box(
        self, Vector3(180, 1, 180),
        Vector3(0, -0.5, 0), ground_material, true
    )

func create_roads():
    road_material = make_material(Color(0.16, 0.17, 0.18))
    var line_material = make_material(Color(0.9, 0.82, 0.35))

    create_box(self, Vector3(8, 0.08, 150),
        Vector3(0, 0.04, 0), road_material)
    create_box(self, Vector3(150, 0.08, 8),
        Vector3(0, 0.05, 0), road_material)

    for z in range(-65, 70, 10):
        create_box(self, Vector3(0.16, 0.02, 4),
            Vector3(0, 0.09, z), line_material)

func create_building(pos: Vector3, size: Vector3, color: Color):
    var material = make_material(color)
    create_box(self, size, pos + Vector3(0, size.y / 2, 0),
        material, true)

    var roof_material = make_material(Color(0.22, 0.19, 0.17))
    create_box(self, Vector3(size.x + 0.5, 0.35, size.z + 0.5),
        pos + Vector3(0, size.y + 0.15, 0), roof_material)

func create_city():
    var colors = [
        Color(0.65, 0.67, 0.7),
        Color(0.78, 0.72, 0.61),
        Color(0.58, 0.64, 0.7),
        Color(0.72, 0.65, 0.58)
    ]

    for i in range(4):
        for j in range(3):
            var x = -34.0 + i * 10.0
            var z = -25.0 + j * 13.0
            var height = 7.0 + float((i * 3 + j) % 4) * 3.0
            create_building(
                Vector3(x, 0, z),
                Vector3(7, height, 8),
                colors[(i + j) % colors.size()]
            )

func create_village():
    var colors = [
        Color(0.78, 0.66, 0.48),
        Color(0.72, 0.72, 0.58),
        Color(0.65, 0.57, 0.46)
    ]

    for i in range(4):
        for j in range(3):
            var x = 28.0 + i * 12.0
            var z = -27.0 + j * 18.0

            create_building(
                Vector3(x, 0, z),
                Vector3(7, 4.2, 7),
                colors[(i + j) % colors.size()]
            )

func create_trees():
    var trunk_material = make_material(Color(0.3, 0.18, 0.09))
    var leaf_material = make_material(Color(0.12, 0.32, 0.13))

    for i in range(12):
        var x = -65.0 + i * 11.0
        var z = 48.0

        var trunk = MeshInstance3D.new()
        var trunk_mesh = CylinderMesh.new()
        trunk_mesh.top_radius = 0.18
        trunk_mesh.bottom_radius = 0.28
        trunk_mesh.height = 2.5
        trunk.mesh = trunk_mesh
        trunk.material_override = trunk_material
        trunk.position = Vector3(x, 1.25, z)
        add_child(trunk)

        var leaves = MeshInstance3D.new()
        var leaf_mesh = SphereMesh.new()
        leaf_mesh.radius = 1.5
        leaf_mesh.height = 3.0
        leaves.mesh = leaf_mesh
        leaves.material_override = leaf_material
        leaves.position = Vector3(x, 3.1, z)
        add_child(leaves)

func create_player():
    var player_script = load("res://scripts/player.gd")
    var player = CharacterBody3D.new()
    player.set_script(player_script)
    player.position = Vector3(0, 1.1, 30)
    add_child(player)
