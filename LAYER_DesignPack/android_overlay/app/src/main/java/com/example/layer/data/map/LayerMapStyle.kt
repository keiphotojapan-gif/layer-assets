package com.example.layer.data.map

/**
 * LAYER 3.0 — Custom MapLibre Native Style JSON.
 *
 * Light palette: Land #F6F7F3, Building #E5E8EA, Road #FFFFFF, Primary Road #DCE1DF,
 *                Water #82D2EF, Park #B6E8C9, Label #252A35
 * Dark palette:  Land #18222A, Building #25323A, Road #46525B, Primary Road #65737E,
 *                Water #183E58, Park #244739, Label #E4E7EF
 *
 * Japanese-first labels: coalesce(name:ja, name, name:en)
 * Includes conditional fill-extrusion buildings driven by real OpenMapTiles render_height data.
 */
object LayerMapStyle {
    const val OPENFREEMAP_PLANET_SOURCE = "https://tiles.openfreemap.org/planet"
    const val OPENFREEMAP_GLYPHS = "https://tiles.openfreemap.org/fonts/{fontstack}/{range}.pbf"
    const val VECTOR_LIGHT_URL = "https://tiles.openfreemap.org/styles/liberty"
    const val VECTOR_DARK_URL = "https://tiles.openfreemap.org/styles/dark"

    fun buildCustomVectorStyleJson(dark: Boolean, enable3dBuildings: Boolean = true): String {
        val land = if (dark) "#18222A" else "#F6F7F3"
        val building = if (dark) "#25323A" else "#E5E8EA"
        val buildingTop = if (dark) "#303F48" else "#E8EAED"
        val road = if (dark) "#46525B" else "#FFFFFF"
        val roadMajor = if (dark) "#65737E" else "#DCE1DF"
        val roadCasing = if (dark) "#1E222B" else "#DCE3E0"
        val water = if (dark) "#183E58" else "#82D2EF"
        val park = if (dark) "#244739" else "#B6E8C9"
        val label = if (dark) "#E4E7EF" else "#252A35"
        val labelHalo = if (dark) "#18222A" else "#F6F7F3"
        val rail = if (dark) "#4B5263" else "#C2C8D4"
        val lightColor = if (dark) "#9EB2FF" else "#FFFFFF"

        val buildingLayer = if (enable3dBuildings) {
            """
            {
              "id": "layer-buildings-3d",
              "type": "fill-extrusion",
              "source": "openmaptiles",
              "source-layer": "building",
              "minzoom": 14,
              "filter": ["!", ["has", "hide_3d"]],
              "paint": {
                "fill-extrusion-color": [
                  "interpolate", ["linear"], ["zoom"],
                  14, "$building",
                  16, "$buildingTop"
                ],
                "fill-extrusion-height": ["coalesce", ["get", "render_height"], 0],
                "fill-extrusion-base": ["coalesce", ["get", "render_min_height"], 0],
                "fill-extrusion-opacity": 0.88
              }
            }
            """.trimIndent()
        } else {
            """
            {
              "id": "layer-buildings-2d",
              "type": "fill",
              "source": "openmaptiles",
              "source-layer": "building",
              "minzoom": 13,
              "paint": {
                "fill-color": "$building",
                "fill-opacity": 0.92
              }
            }
            """.trimIndent()
        }

        return """
            {
              "version": 8,
              "name": "LAYER 3.0 ${if (dark) "Dark" else "Light"}",
              "glyphs": "$OPENFREEMAP_GLYPHS",
              "light": {
                "anchor": "viewport",
                "color": "$lightColor",
                "intensity": ${if (dark) "0.35" else "0.42"},
                "position": [1.3, 210, 35]
              },
              "sources": {
                "openmaptiles": {
                  "type": "vector",
                  "url": "$OPENFREEMAP_PLANET_SOURCE",
                  "attribution": "© OpenStreetMap contributors © OpenFreeMap"
                }
              },
              "layers": [
                {
                  "id": "layer-background",
                  "type": "background",
                  "paint": { "background-color": "$land" }
                },
                {
                  "id": "layer-park",
                  "type": "fill",
                  "source": "openmaptiles",
                  "source-layer": "park",
                  "paint": { "fill-color": "$park", "fill-opacity": ${if (dark) "0.78" else "0.86"} }
                },
                {
                  "id": "layer-landuse-green",
                  "type": "fill",
                  "source": "openmaptiles",
                  "source-layer": "landuse",
                  "filter": ["in", "class", "park", "grass", "cemetery", "stadium", "pitch"],
                  "paint": { "fill-color": "$park", "fill-opacity": 0.65 }
                },
                {
                  "id": "layer-water",
                  "type": "fill",
                  "source": "openmaptiles",
                  "source-layer": "water",
                  "paint": { "fill-color": "$water" }
                },
                {
                  "id": "layer-waterway",
                  "type": "line",
                  "source": "openmaptiles",
                  "source-layer": "waterway",
                  "paint": {
                    "line-color": "$water",
                    "line-width": ["interpolate", ["linear"], ["zoom"], 8, 1, 14, 4]
                  }
                },
                {
                  "id": "layer-road-minor-casing",
                  "type": "line",
                  "source": "openmaptiles",
                  "source-layer": "transportation",
                  "filter": ["in", "class", "minor", "service", "street"],
                  "layout": { "line-cap": "round", "line-join": "round" },
                  "paint": {
                    "line-color": "$roadCasing",
                    "line-width": ["interpolate", ["linear"], ["zoom"], 12, 1.1, 16, 5.2]
                  }
                },
                {
                  "id": "layer-road-minor",
                  "type": "line",
                  "source": "openmaptiles",
                  "source-layer": "transportation",
                  "filter": ["in", "class", "minor", "service", "street"],
                  "layout": { "line-cap": "round", "line-join": "round" },
                  "paint": {
                    "line-color": "$road",
                    "line-width": ["interpolate", ["linear"], ["zoom"], 12, 0.8, 16, 4.2]
                  }
                },
                {
                  "id": "layer-road-major",
                  "type": "line",
                  "source": "openmaptiles",
                  "source-layer": "transportation",
                  "filter": ["in", "class", "primary", "secondary", "tertiary", "trunk", "motorway"],
                  "layout": { "line-cap": "round", "line-join": "round" },
                  "paint": {
                    "line-color": "$roadMajor",
                    "line-width": ["interpolate", ["linear"], ["zoom"], 6, 0.8, 12, 2.2, 16, 6.5]
                  }
                },
                {
                  "id": "layer-rail",
                  "type": "line",
                  "source": "openmaptiles",
                  "source-layer": "transportation",
                  "filter": ["==", "class", "rail"],
                  "paint": {
                    "line-color": "$rail",
                    "line-width": ["interpolate", ["linear"], ["zoom"], 10, 0.8, 16, 2.2],
                    "line-dasharray": [3, 2]
                  }
                },
                $buildingLayer,
                {
                  "id": "layer-road-labels",
                  "type": "symbol",
                  "source": "openmaptiles",
                  "source-layer": "transportation_name",
                  "minzoom": 15,
                  "layout": {
                    "symbol-placement": "line",
                    "text-field": ["coalesce", ["get", "name:ja"], ["get", "name"], ["get", "name:en"]],
                    "text-font": ["Noto Sans Regular"],
                    "text-size": ["interpolate", ["linear"], ["zoom"], 15, 9, 18, 12]
                  },
                  "paint": {
                    "text-color": "$label",
                    "text-halo-color": "$labelHalo",
                    "text-halo-width": 0.85
                  }
                },
                {
                  "id": "layer-place-labels",
                  "type": "symbol",
                  "source": "openmaptiles",
                  "source-layer": "place",
                  "minzoom": 4,
                  "layout": {
                    "text-field": ["coalesce", ["get", "name:ja"], ["get", "name"], ["get", "name:en"]],
                    "text-font": ["Noto Sans Regular"],
                    "text-size": ["interpolate", ["linear"], ["zoom"], 5, 11, 12, 12, 16, 13, 19, 14],
                    "text-padding": 4,
                    "text-allow-overlap": false
                  },
                  "paint": {
                    "text-color": "$label",
                    "text-halo-color": "$labelHalo",
                    "text-halo-width": 1.1
                  }
                }
              ]
            }
        """.trimIndent()
    }

    fun buildRasterStyleJson(dark: Boolean): String {
        val bg = if (dark) "#18222A" else "#F6F7F3"
        val tileSub = if (dark) "dark_all" else "light_all"
        return """
            {
              "version": 8,
              "name": "LAYER 3.0 Raster ${if (dark) "Dark" else "Light"}",
              "sources": {
                "osm_raster": {
                  "type": "raster",
                  "tiles": [
                    "https://a.basemaps.cartocdn.com/rastertiles/$tileSub/{z}/{x}/{y}@2x.png",
                    "https://b.basemaps.cartocdn.com/rastertiles/$tileSub/{z}/{x}/{y}@2x.png",
                    "https://c.basemaps.cartocdn.com/rastertiles/$tileSub/{z}/{x}/{y}@2x.png"
                  ],
                  "tileSize": 256,
                  "attribution": "© OpenStreetMap contributors © CARTO"
                }
              },
              "layers": [
                {
                  "id": "layer-bg",
                  "type": "background",
                  "paint": { "background-color": "$bg" }
                },
                {
                  "id": "osm-layer",
                  "type": "raster",
                  "source": "osm_raster",
                  "minzoom": 0,
                  "maxzoom": 20,
                  "paint": {
                    "raster-opacity": 0.94,
                    "raster-saturation": ${if (dark) "-0.12" else "0.08"}
                  }
                }
              ]
            }
        """.trimIndent()
    }

    fun buildOfflineCanvasStyleJson(dark: Boolean): String {
        val bg = if (dark) "#18222A" else "#F6F7F3"
        return """
            {
              "version": 8,
              "name": "LAYER Offline Canvas",
              "sources": {},
              "layers": [
                {
                  "id": "layer-bg",
                  "type": "background",
                  "paint": { "background-color": "$bg" }
                }
              ]
            }
        """.trimIndent()
    }
}
