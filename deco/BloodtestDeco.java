package deco;

public class BloodtestDeco implements HealthServiceDeco
{
	HealthServiceDeco a;

	public BloodtestDeco(HealthServiceDeco h)
	{
		this.a = h;
	}

	@Override
	public String getDescription()
	{ return a.getDescription() + "\n[Full Blood test]   " + getCost(); }

	@Override
	public double getCost()
	{ // TODO Auto-generated method stub
		return a.getCost() + 50;
	}

}
