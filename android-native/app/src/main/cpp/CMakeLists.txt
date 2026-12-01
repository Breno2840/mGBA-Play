cmake_minimum_required(VERSION 3.22.1)
project(mgbaplay LANGUAGES C CXX)

set(CMAKE_POSITION_INDEPENDENT_CODE ON)

# Build the repository's real mGBA C core as a static Android library.
# LIBMGBA_ONLY disables desktop frontends; only GBA is enabled for this app.
set(LIBMGBA_ONLY ON CACHE BOOL "" FORCE)
set(BUILD_STATIC ON CACHE BOOL "" FORCE)
set(BUILD_SHARED OFF CACHE BOOL "" FORCE)
set(M_CORE_GBA ON CACHE BOOL "" FORCE)
set(M_CORE_GB OFF CACHE BOOL "" FORCE)
set(ENABLE_VFS ON CACHE BOOL "" FORCE)
set(DISABLE_DEPS ON CACHE BOOL "" FORCE)

add_subdirectory(${CMAKE_CURRENT_LIST_DIR}/../../../../../ ${CMAKE_CURRENT_BINARY_DIR}/mgba-core)

add_library(mgbaplay SHARED native-lib.cpp)
target_include_directories(mgbaplay PRIVATE
    ${CMAKE_CURRENT_LIST_DIR}/../../../../../include
    ${CMAKE_CURRENT_BINARY_DIR}/mgba-core/include
)
target_link_libraries(mgbaplay PRIVATE mgba)

# mCore is a public struct whose layout depends on the same feature macros
# used to compile libmgba. Mirror those definitions in the JNI translation unit
# to prevent reading function pointers at the wrong offsets.
get_target_property(MGBA_CORE_DEFINITIONS mgba COMPILE_DEFINITIONS)
if(MGBA_CORE_DEFINITIONS)
    target_compile_definitions(mgbaplay PRIVATE ${MGBA_CORE_DEFINITIONS})
endif()

find_library(android-log log)
target_link_libraries(mgbaplay PRIVATE ${android-log})
