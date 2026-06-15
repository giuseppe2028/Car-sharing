export interface AreaFeature {
    type: "Feature";
    id: number;
    properties: {
        density: number;
        month: number;
        year: number;
    };
    geometry: {
        type: "Polygon";
        coordinates: number[][][];
    };
}

export interface AreaFeatureCollection {
    type: "FeatureCollection";
    features: AreaFeature[];
}
