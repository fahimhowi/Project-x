extends Node3D

var rng := RandomNumberGenerator.new()
var ground_material: StandardMaterial3D
var road_material: StandardMaterial3D
var building_material: StandardMaterial3D

const TREE_SCENE := preload("res://assets/models/tree_small_02/tree_small_02.gltf")
const TREE_TARGET := 65
var terrain_noise := FastNoiseLite.new()

func _ready():
    rng.seed = 20261209
    create_environment()
    create_ground()
    create_roads()
    create_city()
    create_village()
    create_trees()
    create_vegetation()
    create_rocks()
    create_player()
    create_day_night()

func create_environment():
    var world_env := WorldEnvironment.new()
    var env := Environment.new()

    env.background_mode = Environment.BG_SKY

    var sky := Sky.new()
    var sky_material := ProceduralSkyMaterial.new()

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

    var sun := DirectionalLight3D.new()
    sun.name = "Sun"
    sun.rotation_degrees = Vector3(-48, -30, 0)
    sun.light_energy = 1.2
    sun.shadow_enabled = true
    add_child(sun)

func terrain_height(x: float, z: float) -> float:
    # Keep roads, city, village and player area flat.
    if abs(x) < 6.0 or abs(z) < 6.0:
        return 0.0

    if x > -42 and x < 5 and z > -32 and z < 8:
        return 0.0

    if x > 21 and x < 72 and z > -34 and z < 17:
        return 0.0

    var distance_from_center := Vector2(x, z).length()
    var hill_factor: float = clampf((distance_from_center - 48.0) / 35.0, 0.0, 1.0)

    var small_hills := terrain_noise.get_noise_2d(x, z) * 2.4
    var large_hills := terrain_noise.get_noise_2d(x * 0.35, z * 0.35) * 5.0

    return (small_hills + large_hills) * hill_factor


func create_ground():
    terrain_noise.seed = 20261210
    terrain_noise.noise_type = FastNoiseLite.TYPE_SIMPLEX
    terrain_noise.frequency = 0.025
    terrain_noise.fractal_octaves = 4
    terrain_noise.fractal_gain = 0.5

    var surface := SurfaceTool.new()
    surface.begin(Mesh.PRIMITIVE_TRIANGLES)

    var segments := 90
    var step := 2.0
    var half_size := 90.0

    for z in range(segments):
        for x in range(segments):
            var x0 := -half_size + x * step
            var x1 := x0 + step
            var z0 := -half_size + z * step
            var z1 := z0 + step

            var p00 := Vector3(x0, terrain_height(x0, z0), z0)
            var p10 := Vector3(x1, terrain_height(x1, z0), z0)
            var p01 := Vector3(x0, terrain_height(x0, z1), z1)
            var p11 := Vector3(x1, terrain_height(x1, z1), z1)

            surface.set_uv(Vector2(p00.x / 12.0, p00.z / 12.0))
            surface.add_vertex(p00)
            surface.set_uv(Vector2(p01.x / 12.0, p01.z / 12.0))
            surface.add_vertex(p01)
            surface.set_uv(Vector2(p10.x / 12.0, p10.z / 12.0))
            surface.add_vertex(p10)

            surface.set_uv(Vector2(p10.x / 12.0, p10.z / 12.0))
            surface.add_vertex(p10)
            surface.set_uv(Vector2(p01.x / 12.0, p01.z / 12.0))
            surface.add_vertex(p01)
            surface.set_uv(Vector2(p11.x / 12.0, p11.z / 12.0))
            surface.add_vertex(p11)

    surface.generate_normals()

    var terrain_mesh := surface.commit()
    var terrain := MeshInstance3D.new()
    terrain.name = "RealisticTerrain"
    terrain.mesh = terrain_mesh

    var grass_noise := FastNoiseLite.new()
    grass_noise.noise_type = FastNoiseLite.TYPE_SIMPLEX
    grass_noise.frequency = 0.08
    grass_noise.fractal_octaves = 5
    grass_noise.fractal_gain = 0.55

    var grass_texture := NoiseTexture2D.new()
    grass_texture.noise = grass_noise
    grass_texture.width = 512
    grass_texture.height = 512
    grass_texture.seamless = true

    var material := StandardMaterial3D.new()
    material.albedo_color = Color(0.55, 0.72, 0.48)
    material.albedo_texture = grass_texture
    material.roughness = 1.0
    material.metallic = 0.0
    terrain.material_override = material

    add_child(terrain)
    terrain.create_trimesh_collision()

func create_roads():
    road_material = StandardMaterial3D.new()
    road_material.albedo_color = Color(0.16, 0.16, 0.17)

    make_road(Vector3(0, 0.03, 0), Vector3(8, 0.12, 180))
    make_road(Vector3(0, 0.04, 0), Vector3(180, 0.12, 8))

func make_road(pos: Vector3, dimensions: Vector3):
    var road := MeshInstance3D.new()
    var mesh := BoxMesh.new()
    mesh.size = dimensions
    road.mesh = mesh
    road.position = pos
    road.material_override = road_material
    add_child(road)

func create_city():
    building_material = StandardMaterial3D.new()
    building_material.albedo_color = Color(0.55, 0.58, 0.62)

    for x in range(-34, -3, 10):
        for z in range(-25, 2, 10):
            make_building(Vector3(x, 0, z), Vector3(7, rng.randf_range(8, 20), 7))

func create_village():
    var village_material := StandardMaterial3D.new()
    village_material.albedo_color = Color(0.65, 0.48, 0.30)

    for x in range(28, 65, 12):
        for z in range(-27, 10, 12):
            var height := rng.randf_range(4, 6)
            var house := MeshInstance3D.new()
            var mesh := BoxMesh.new()
            mesh.size = Vector3(7, height, 7)
            house.mesh = mesh
            house.position = Vector3(x, height / 2.0, z)
            house.material_override = village_material
            add_child(house)

func make_building(pos: Vector3, dimensions: Vector3):
    var building := MeshInstance3D.new()
    var mesh := BoxMesh.new()
    mesh.size = dimensions
    building.mesh = mesh
    building.position = pos + Vector3(0, dimensions.y / 2.0, 0)
    building.material_override = building_material
    add_child(building)

func is_tree_position_clear(x: float, z: float) -> bool:
    if abs(x) < 7 or abs(z) < 7:
        return false

    if x > -42 and x < 5 and z > -32 and z < 8:
        return false

    if x > 21 and x < 72 and z > -34 and z < 17:
        return false

    if Vector2(x, z).distance_to(Vector2(0, 30)) < 10:
        return false

    return true

func create_trees():
    var generated := 0
    var attempts := 0

    while generated < TREE_TARGET and attempts < 1000:
        attempts += 1

        var x := rng.randf_range(-85, 85)
        var z := rng.randf_range(-85, 85)

        if not is_tree_position_clear(x, z):
            continue

        var tree := TREE_SCENE.instantiate() as Node3D
        if tree == null:
            continue

        add_child(tree)
        tree.position = Vector3(x, terrain_height(x, z), z)
        tree.rotation.y = rng.randf_range(0.0, TAU)

        var scale_value := rng.randf_range(0.85, 1.25)
        tree.scale = Vector3.ONE * scale_value

        generated += 1

    print("Open World: ", generated, " real trees generated.")

func create_player():
    var player_script = load("res://scripts/player.gd")
    if player_script == null:
        push_error("Player script not found!")
        return

    var player := CharacterBody3D.new()
    player.name = "Player"
    player.set_script(player_script)
    player.position = Vector3(0, 1.1, 30)
    add_child(player)

func create_day_night():
    var day_night_script = load("res://scripts/day_night.gd")
    if day_night_script == null:
        push_error("Day night script not found!")
        return

    var day_night := Node.new()
    day_night.name = "DayNight"
    day_night.set_script(day_night_script)
    add_child(day_night)


func create_vegetation():
    var vegetation_rng := RandomNumberGenerator.new()
    vegetation_rng.seed = 20261211

    var grass_material := StandardMaterial3D.new()
    grass_material.albedo_color = Color(0.25, 0.48, 0.16)
    grass_material.roughness = 1.0

    var bush_material := StandardMaterial3D.new()
    bush_material.albedo_color = Color(0.12, 0.30, 0.10)
    bush_material.roughness = 1.0

    var grass_mesh := SphereMesh.new()
    grass_mesh.radius = 0.35
    grass_mesh.height = 0.7
    grass_mesh.radial_segments = 5
    grass_mesh.rings = 2

    var bush_mesh := SphereMesh.new()
    bush_mesh.radius = 0.8
    bush_mesh.height = 1.3
    bush_mesh.radial_segments = 7
    bush_mesh.rings = 3

    var grass_batch := MultiMesh.new()
    grass_batch.transform_format = MultiMesh.TRANSFORM_3D
    grass_batch.mesh = grass_mesh
    grass_batch.instance_count = 180

    var grass_node := MultiMeshInstance3D.new()
    grass_node.name = "GrassPatches"
    grass_node.multimesh = grass_batch
    grass_node.material_override = grass_material
    add_child(grass_node)

    var grass_index := 0
    for i in range(180):
        var x := vegetation_rng.randf_range(-85.0, 85.0)
        var z := vegetation_rng.randf_range(-85.0, 85.0)

        if not is_tree_position_clear(x, z):
            continue

        if terrain_height(x, z) < 0.5:
            continue

        var position := Vector3(x, terrain_height(x, z) + 0.15, z)
        var scale_value := vegetation_rng.randf_range(0.6, 1.4)

        grass_batch.set_instance_transform(
            grass_index,
            Transform3D(
                Basis().scaled(Vector3.ONE * scale_value),
                position
            )
        )
        grass_index += 1

    grass_batch.instance_count = grass_index

    var bush_batch := MultiMesh.new()
    bush_batch.transform_format = MultiMesh.TRANSFORM_3D
    bush_batch.mesh = bush_mesh
    bush_batch.instance_count = 35

    var bush_node := MultiMeshInstance3D.new()
    bush_node.name = "NaturalBushes"
    bush_node.multimesh = bush_batch
    bush_node.material_override = bush_material
    add_child(bush_node)

    var bush_index := 0
    for i in range(35):
        var x := vegetation_rng.randf_range(-85.0, 85.0)
        var z := vegetation_rng.randf_range(-85.0, 85.0)

        if not is_tree_position_clear(x, z):
            continue

        var position := Vector3(x, terrain_height(x, z) + 0.4, z)
        var scale_value := vegetation_rng.randf_range(0.7, 1.3)

        bush_batch.set_instance_transform(
            bush_index,
            Transform3D(
                Basis().scaled(Vector3.ONE * scale_value),
                position
            )
        )
        bush_index += 1

    bush_batch.instance_count = bush_index

    print("Vegetation: grass patches and bushes generated.")

func create_rocks():
    var rock_rng := RandomNumberGenerator.new()
    rock_rng.seed = 20261212

    var rock_material := StandardMaterial3D.new()
    rock_material.albedo_color = Color(0.34, 0.33, 0.30)
    rock_material.roughness = 1.0

    var rock_mesh := SphereMesh.new()
    rock_mesh.radius = 1.0
    rock_mesh.height = 1.6
    rock_mesh.radial_segments = 8
    rock_mesh.rings = 5

    var rock_batch := MultiMesh.new()
    rock_batch.transform_format = MultiMesh.TRANSFORM_3D
    rock_batch.mesh = rock_mesh
    rock_batch.instance_count = 45

    var rock_node := MultiMeshInstance3D.new()
    rock_node.name = "NaturalRockClusters"
    rock_node.multimesh = rock_batch
    rock_node.material_override = rock_material
    add_child(rock_node)

    var rock_index := 0

    for i in range(45):
        var x := rock_rng.randf_range(-85.0, 85.0)
        var z := rock_rng.randf_range(-85.0, 85.0)

        if not is_tree_position_clear(x, z):
            continue

        var y := terrain_height(x, z)
        if y < 0.8:
            continue

        var position := Vector3(x, y + 0.35, z)
        var scale_value := rock_rng.randf_range(0.35, 1.5)

        var rotation := Basis.from_euler(Vector3(
            rock_rng.randf_range(-0.3, 0.3),
            rock_rng.randf_range(0.0, TAU),
            rock_rng.randf_range(-0.3, 0.3)
        ))

        rock_batch.set_instance_transform(
            rock_index,
            Transform3D(
                rotation.scaled(Vector3(
                    scale_value * rock_rng.randf_range(0.8, 1.3),
                    scale_value * rock_rng.randf_range(0.6, 1.0),
                    scale_value * rock_rng.randf_range(0.8, 1.3)
                )),
                position
            )
        )
        rock_index += 1

    rock_batch.instance_count = rock_index

    print("Rocks: ", rock_index, " natural rocks generated.")
