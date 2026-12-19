# Diagrama UML — Arquitetura do Projeto ISCTECraft

## Diagrama de Classes e Packages

```mermaid
classDiagram
    direction TB

    namespace jogo {
        class Jogo {
            +main(args)
        }
    }

    namespace jogo_appstate {
        class CicloDiaNoiteAppState
        class CombateAppState
        class GameLogicAppState
        class HudAppState
        class InputAppState
        class InteractionAppState
        class PlayerAppState
        class RenderAppState
        class WorldAppState
    }

    namespace jogo_engine {
        class GameRegistry
        class RenderIndex
    }

    namespace jogo_framework_math {
        class Vec3
    }

    namespace jogo_util {
        class ProcTextures
    }

    namespace jogo_gameobject {
        class GameObject
    }

    namespace jogo_voxel {
        class Chunk
        class GeradorArvores
        class GeradorTerreno
        class MeshBuilder
        class TerrenoVoxel
        class VoxelBlock
        class VoxelBlockType
        class VoxelPalette
        class VoxelWorld
    }

    namespace jogo_voxel_blocks {
        class AirBlockType
        class BarricadeBlockType
        class DirtBlockType
        class GrassBlockType
        class IceBlockType
        class LeavesBlockType
        class SandBlockType
        class StoneBlockType
        class WaterBlockType
        class WoodBlockType
    }

    namespace jogo_acoes {
        class AcoesDemo
        class ConstrucaoDemo
        class GestorAcoes
        class Mensageiro
        class OuvinteMensagens {
            <<interface>>
        }
        class SistemaConstrucao
        class SistemaRecolha
    }

    namespace jogo_hud {
        class BarraHud
        class Desenho
        class Icones
        class PainelHud
        class SlotHud
        class TextoHud
    }

    namespace jogo_inventory {
        class Inventory
        class InventoryDemo
        class InventoryException
        class InventoryFullException
        class ItemNotFoundException
    }

    namespace jogo_crafting {
        class CraftingManager
        class CraftingShopDemo
        class Recipe
        class RecipeIngredient
        class CraftingException
        class InsufficientResourcesException
        class InvalidRecipeException
    }

    namespace jogo_loot {
        class LootCraftingAllyDemo
        class LootEntry
        class LootResult
        class LootTable
        class Rarity {
            <<enumeration>>
        }
    }

    namespace jogo_shop {
        class Shop
        class ShopOffer
        class ShopException
        class InsufficientPointsException
        class ShopItemNotFoundException
    }

    namespace jogo_persistence {
        class SaveManager
        class SaveData
        class GestorHighscores
        class TabelaHighscores
        class EntradaHighscore
    }

    Jogo --> WorldAppState
    Jogo --> PlayerAppState
    Jogo --> InputAppState
    Jogo --> InteractionAppState
    Jogo --> GameLogicAppState
    Jogo --> CombateAppState
    Jogo --> CicloDiaNoiteAppState
    Jogo --> HudAppState
    Jogo --> RenderAppState

    RenderAppState --> RenderIndex
    WorldAppState --> VoxelWorld
    VoxelWorld --> TerrenoVoxel
    TerrenoVoxel --> Chunk
    TerrenoVoxel --> GeradorTerreno
    TerrenoVoxel --> GeradorArvores
    VoxelWorld --> MeshBuilder
    VoxelBlock --> VoxelBlockType
    VoxelWorld --> VoxelPalette

    VoxelBlockType <|-- AirBlockType
    VoxelBlockType <|-- BarricadeBlockType
    VoxelBlockType <|-- DirtBlockType
    VoxelBlockType <|-- GrassBlockType
    VoxelBlockType <|-- IceBlockType
    VoxelBlockType <|-- LeavesBlockType
    VoxelBlockType <|-- SandBlockType
    VoxelBlockType <|-- StoneBlockType
    VoxelBlockType <|-- WaterBlockType
    VoxelBlockType <|-- WoodBlockType

    GameObject --> Vec3
    MeshBuilder --> ProcTextures

    InputAppState --> GestorAcoes
    GestorAcoes --> SistemaConstrucao
    GestorAcoes --> SistemaRecolha
    Mensageiro --> OuvinteMensagens

    HudAppState --> BarraHud
    HudAppState --> PainelHud
    HudAppState --> SlotHud
    HudAppState --> TextoHud
    PainelHud --> Desenho
    SlotHud --> Icones

    CraftingManager --> Recipe
    Recipe *-- RecipeIngredient
    CraftingManager --> Inventory

    Shop --> ShopOffer
    Shop --> Inventory

    LootTable *-- LootEntry
    LootEntry --> Rarity
    LootTable --> LootResult

    SaveManager --> SaveData
    GestorHighscores --> TabelaHighscores
    TabelaHighscores *-- EntradaHighscore
```