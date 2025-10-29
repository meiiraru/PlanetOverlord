package overlord;

import cinnamon.model.MaterialManager;
import cinnamon.model.material.Material;
import cinnamon.utils.Resource;

public class PlanetType {
    public static Material get(String type) {
        return MaterialManager.load(new Resource("overlord", "planet_types/" + type + "/" + type + ".mtl"), "sphere");
    }
}
