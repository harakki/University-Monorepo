#include <iostream>
#include <list>

#include "CJSONLoader.hpp"
#include "CJSONPersonLoaderFactory.hpp"
#include "CXMLLoader.hpp"
#include "CXMLPersonLoaderFactory.hpp"

int main() {
  CJSONPersonLoaderFactory json_people_loader_factory;

  std::cout << "----JSON LF---- "
            << json_people_loader_factory.isMatch("person.json") << std::endl;

  if (json_people_loader_factory.isMatch("person.json")) {
    CAbstractPersonLoader *people_loader =
        json_people_loader_factory.createLoader();

    std::list<CPerson> people = people_loader->load("person.json");

    for (CPerson &person : people) {
      std::cout << person.getFirstName() << " " << person.getLastName()
                << " is " << person.getAge() << " years old." << std::endl;
    }
  } else {
    std::cerr << "File extension isn't match!" << std::endl;
  };

  CXMLPersonLoaderFactory xml_people_loader_factory;

  std::cout << "\n----XML LF---- "
            << xml_people_loader_factory.isMatch("person.xml") << std::endl;

  if (xml_people_loader_factory.isMatch("person.xml")) {
    CAbstractPersonLoader *people_loader =
        xml_people_loader_factory.createLoader();

    std::list<CPerson> people = people_loader->load("person.xml");

    for (CPerson &person : people) {
      std::cout << person.getFirstName() << " " << person.getLastName()
                << " is " << person.getAge() << " years old." << std::endl;
    }
  } else {
    std::cerr << "File extension isn't match!" << std::endl;
  };

  return 0;
}
