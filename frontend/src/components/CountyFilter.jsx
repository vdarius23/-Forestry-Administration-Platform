import Form from "react-bootstrap/Form";

function CountyFilter({ options, selected, onChange }) {
  function toggleCounty(county) {
    if (selected.includes(county)) {
      onChange(selected.filter((item) => item !== county));
      return;
    }
    onChange([...selected, county]);
  }

  return (
    <div className="county-filter">
      {options.map((county) => (
        <Form.Check
          inline
          key={county}
          type="checkbox"
          id={`county-${county}`}
          label={county}
          checked={selected.includes(county)}
          onChange={() => toggleCounty(county)}
        />
      ))}
    </div>
  );
}

export default CountyFilter;

